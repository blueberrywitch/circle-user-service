package ru.circle.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.circle.user.entity.DeeplinkInvite;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeeplinkInviteRepository extends JpaRepository<DeeplinkInvite, UUID> {

    Optional<DeeplinkInvite> findByCode(String code);

    List<DeeplinkInvite> findAllByInviterUserIdOrderByCreatedAtDesc(UUID inviterUserId);
}
