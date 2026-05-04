package ru.circle.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.circle.common.exception.ConflictException;
import ru.circle.common.exception.NotFoundException;
import ru.circle.common.exception.ValidationException;
import ru.circle.common.util.DeeplinkGenerator;
import ru.circle.user.dto.response.InviteResponse;
import ru.circle.user.entity.DeeplinkInvite;
import ru.circle.user.mapper.InviteMapper;
import ru.circle.user.repository.DeeplinkInviteRepository;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class InviteService {

    private final DeeplinkInviteRepository deeplinkInviteRepository;
    private final UserEventPublisher userEventPublisher;
    private final InviteMapper inviteMapper;
    private final RedissonClient redissonClient;

    @Value("${circle.user.invite-expiration:7d}")
    private Duration inviteExpiration;

    @Value("${circle.user.deeplink-base-url:https://circle.app/invite/}")
    private String deeplinkBaseUrl;

    @Transactional
    public InviteResponse createInvite(UUID userId) {
        DeeplinkInvite invite = new DeeplinkInvite();
        invite.setCode(DeeplinkGenerator.generateCode());
        invite.setInviterUserId(userId);
        invite.setExpiresAt(Instant.now().plus(inviteExpiration));

        deeplinkInviteRepository.save(invite);
        log.info("Invite created: code={}, userId={}", invite.getCode(), userId);
        return inviteMapper.toResponse(invite, deeplinkBaseUrl);
    }

    public InviteResponse getInvite(String code) {
        DeeplinkInvite invite = deeplinkInviteRepository.findByCode(code)
                .orElseThrow(() -> new NotFoundException("Invite not found"));

        if (invite.isUsed()) {
            throw new ValidationException("Invite already used");
        }
        if (invite.getExpiresAt().isBefore(Instant.now())) {
            throw new ValidationException("Invite expired");
        }

        return inviteMapper.toResponse(invite, deeplinkBaseUrl);
    }

    public List<InviteResponse> getMyInvites(UUID userId) {
        return deeplinkInviteRepository.findAllByInviterUserIdOrderByCreatedAtDesc(userId).stream()
                .map(invite -> inviteMapper.toResponse(invite, deeplinkBaseUrl))
                .toList();
    }

    @Transactional
    public void activateInvite(String code, UUID newUserId) {
        String lockKey = "lock:invite:" + code;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            if (!lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                throw new ConflictException("Invite activation in progress");
            }

            DeeplinkInvite invite = deeplinkInviteRepository.findByCode(code)
                    .orElseThrow(() -> new NotFoundException("Invite not found"));

            if (invite.isUsed()) {
                throw new ConflictException("Invite already used");
            }
            if (invite.getExpiresAt().isBefore(Instant.now())) {
                throw new ValidationException("Invite expired");
            }

            invite.setUsed(true);
            invite.setUsedByUserId(newUserId);
            invite.setUsedAt(Instant.now());
            deeplinkInviteRepository.save(invite);

            userEventPublisher.publishFriendRegistered(newUserId, null, invite.getInviterUserId());

            log.info("Invite activated: code={}, by={}", code, newUserId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ConflictException("Operation interrupted");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
