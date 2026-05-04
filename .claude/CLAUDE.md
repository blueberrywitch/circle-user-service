# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Сервис `circle-user-service` — Spring Boot модуль мультимодульного Maven-проекта Circle. Общие соглашения и контекст всех сервисов лежат в корневом `../.claude/CLAUDE.md` — этот файл фиксирует только то, что специфично для user-service.

## Команды

Запускать из корня репозитория (`../`), модуль активируется флагом `-pl circle-user-service`:

- Запуск приложения: `mvn -pl circle-user-service spring-boot:run -am` (порт 8082, требует поднятые Postgres/Redis/RabbitMQ/MinIO из `docker/docker-compose.yml`)
- Компиляция: `mvn -pl circle-user-service compile -q -am`
- Тесты модуля: `mvn -pl circle-user-service test -q`
- Один тест: `mvn -pl circle-user-service test -Dtest=ИмяТеста -q` (или `ИмяТеста#метод`)
- Сборка JAR: `mvn -pl circle-user-service package -DskipTests -am`
- Инфраструктура: `docker compose -f docker/docker-compose.yml up -d` (Postgres `users_db` user/pass `circle`/`circle_secret`, MinIO bucket `circle-photos`)
- DB-консоль: `docker exec -it <postgres-container> psql -U circle -d users_db`
- Миграции применяются Liquibase автоматически на старте (`db/changelog/db.changelog-master.yaml`); `spring.jpa.hibernate.ddl-auto=validate` — схему править только через миграции в `src/main/resources/db/changelog/migrations/`.

## Архитектура модуля

Стандартная трёхслойная Spring Boot структура (`controller -> service -> repository`), пакет `ru.circle.user`. Точка входа `UserServiceApplication` сканирует `ru.circle.user` + `ru.circle.common` (общий модуль с BaseEntity, исключениями, DTO, конфигом RabbitMQ, JWT-фильтром). `@EnableCaching` активен глобально.

### Доменные блоки

- **UserProfile** (`UserProfileService` / `UserProfileController`) — публичный профиль, soft-delete (`deleted` + `deletedAt`), индекс `displayNameLower` для поиска без учёта регистра, `username` уникален и автогенерируется из displayName при создании. Кеш `user:profile` с ключом `userId`.
- **Circle** (`CircleService` / `CircleController` / `CirclePhotoController`) — круги пользователя. При создании профиля автоматически создаются три системных круга (`FAMILY`, `CLOSE_FRIENDS`, `FRIENDS`); `CUSTOM`-круги ограничены лимитом `circle.user.free-custom-circle-limit` (3) на FREE-плане. Удалять можно только `CUSTOM`. Кеш `user:circles` (по `userId`) и `user:circle:members` (по `circleId`).
- **CircleMember** — связь круга с другом. Добавление требует существующей дружбы (`FriendshipStatus.ACCEPTED` в одну сторону).
- **Friendship** (`FriendshipService` / `FriendshipController`) — двунаправленная (две записи на принятую дружбу). При accept создаётся «зеркало», при remove удаляются обе записи + все связанные `CircleMember`. Параллельные запросы защищены Redisson-локом `lock:friendship:<sortedUserIds>`. Кеш `user:friends` (по `userId`).
- **DeeplinkInvite** (`InviteService` / `InviteController`) — пригласительные коды. `activateInvite` под Redisson-локом `lock:invite:<code>`, публикует `UserFriendRegistered` для notification-service.
- **AutoFriendshipConsumer** — слушает `user.auto-friendship`, на `UserRegisteredViaInvite` создаёт двустороннюю `ACCEPTED`-дружбу между inviter и новым пользователем; провал бросает `AmqpRejectAndDontRequeueException` (без requeue, уйдёт в DLX).

### Внешние API контуры

- `/api/v1/**` — пользовательские endpoint'ы, требуют JWT (`JwtAuthenticationFilter` из circle-common, `@AuthenticationPrincipal UserPrincipal`).
- `/internal/v1/users/**` (`InternalUserController`) — межсервисные вызовы (auth->user create profile, event/diary/notification batch lookups), `permitAll` в `SecurityConfig` — защита на уровне gateway/network.
- `/swagger-ui.html`, `/v3/api-docs/**`, `/actuator/**` — `permitAll`.

### Хранилище фото и интеграция с S3

- `CircleStorageClient` использует AWS SDK v2 S3 напрямую (не через diary-service). Bucket общий с другими сервисами, prefix `circles/{ownerId}/`.
- Двухфазный upload: `POST /api/v1/circles/photo` (multipart, лимит 5MB application-level / 10MB Tomcat) -> public URL -> клиент шлёт URL в `CreateCircleRequest`/`UpdateCircleRequest`. `MaxUploadSizeExceededException` маппится в 413 в circle-common GlobalExceptionHandler.
- При замене `photoUrl` в `updateCircle`, при `deleteCircle`, при отдельном `DELETE /api/v1/circles/{id}/photo` старый файл удаляется из S3 (`storageClient.deleteByUrl`, best-effort с warn-логом).
- Конфиг: `UserStorageProperties` (`@ConfigurationProperties(prefix = "circle")`) — биндит `storage-*` поля. Сосуществует с `UserServiceProperties(prefix = "circle.user")`: Spring Boot биндит только объявленные поля, конфликта нет — но при добавлении новых `circle.*` свойств проверяй оба класса.

### Кеш и сериализация

`CacheConfig` переопределяет дефолтный `JdkSerializationRedisSerializer` на `GenericJackson2JsonRedisSerializer` с `JavaTimeModule` и видимостью `ALL/ANY`. Без этого Java records (`@Cacheable` методы возвращают `*Response`) падают при сериализации. TTL 10 минут.

### События RabbitMQ

- Publish: `UserEventPublisher` шлёт `UserFriendRequestSent` и `UserFriendRegistered` в `circle.users` exchange (routing keys из `RabbitMQConfig` в circle-common).
- Consume: `AutoFriendshipConsumer` на `user.auto-friendship` — синхронный (без `@Async`), `@Transactional`, идемпотентность за счёт проверки `existsByUserIdAndFriendUserId` + catch `DataIntegrityViolationException` на уникальном констрейнте.

## Known Gotchas (специфичные для user-service)

Полный список общих проектных ловушек — в корневом `../.claude/CLAUDE.md`. Здесь — только то, что трогает именно этот модуль:

- **Лимит circle.user.free-custom-circle-limit захардкожен в `CircleService`** константой `FREE_CUSTOM_CIRCLE_LIMIT = 3`, а не читается из `UserServiceProperties` — при изменении правила меняй оба места (или прокинь properties в сервис).
- **`UserProfileService.createProfile` ловит `DataIntegrityViolationException` на username** и пробует сгенерировать заново один раз — гонка возможна, но ретрай однократный.
- **`generateUsername`** обрезает до 20 символов, фоллбек — `base + "-" + 8-char UUID` если 100 числовых суффиксов заняты.
- **Soft-delete профиля затирает PII** (`displayName=Deleted User`, `bio=null`, `avatarUrl=null`, `phone=null`) и ставит `deleted=true`. Все query методы используют `findByIdAndDeletedFalse` / `findAllByIdInAndDeletedFalse` — новые запросы должны соблюдать это.
- **Двунаправленная дружба**: при `removeFriend` обязательно удалять обе строки и `CircleMember` с обеих сторон (см. `FriendshipService.removeFriend`). Любое нарушение приведёт к «висячим» членствам.
- **Redisson-локи на дружбу** строятся по отсортированным UUID (`buildFriendshipLockKey`), чтобы оба направления взяли один и тот же лок. Не меняй порядок без переноса той же логики.
- **`InternalUserController` без auth** — добавлять туда endpoint'ы только для server-to-server, никогда для клиентских.
- **Spring Security**: `dispatcherTypeMatchers(ERROR, ASYNC).permitAll()` + `requestMatchers("/error").permitAll()` обязательны (см. корневой CLAUDE.md). При добавлении новых правил — не сломай порядок: `permitAll` правила идут до `anyRequest().authenticated()`.

## Тесты

Каталог `src/test/java/ru/circle/user/` пока пустой. Базовая инфраструктура для интеграционных тестов: Testcontainers (`postgresql`, `junit-jupiter`) уже подключены в `pom.xml`. Юниты — Mockito через `spring-boot-starter-test`.
