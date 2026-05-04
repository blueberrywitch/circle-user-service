package ru.circle.user.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.circle.common.event.UserRegisteredViaInvite;
import ru.circle.user.entity.DeeplinkInvite;
import ru.circle.user.entity.Friendship;
import ru.circle.user.enums.FriendshipStatus;
import ru.circle.user.repository.DeeplinkInviteRepository;
import ru.circle.user.repository.FriendshipRepository;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class AutoFriendshipConsumer {

    private final FriendshipRepository friendshipRepository;
    private final DeeplinkInviteRepository deeplinkInviteRepository;

    @RabbitListener(queues = "user.auto-friendship")
    @Transactional
    public void handleUserRegisteredViaInvite(UserRegisteredViaInvite event) {
        log.info("Received UserRegisteredViaInvite: newUser={}, inviteCode={}",
                event.getNewUserId(), event.getInviteCode());

        try {
            DeeplinkInvite invite = deeplinkInviteRepository.findByCode(event.getInviteCode())
                    .orElse(null);

            if (invite == null) {
                log.warn("Invite not found for code={}", event.getInviteCode());
                return;
            }

            UUID inviterUserId = invite.getInviterUserId();
            UUID newUserId = event.getNewUserId();

            if (friendshipRepository.existsByUserIdAndFriendUserId(inviterUserId, newUserId)
                    || friendshipRepository.existsByUserIdAndFriendUserId(newUserId, inviterUserId)) {
                log.info("Friendship already exists between {} and {}", inviterUserId, newUserId);
                return;
            }

            saveIfAbsent(inviterUserId, newUserId, inviterUserId);
            saveIfAbsent(newUserId, inviterUserId, inviterUserId);

            log.info("Auto-friendship created between inviter={} and newUser={}", inviterUserId, newUserId);
        } catch (Exception e) {
            log.error("AutoFriendshipConsumer failed for newUserId={}", event.getNewUserId(), e);
            throw new AmqpRejectAndDontRequeueException("Processing failed", e);
        }
    }

    private void saveIfAbsent(UUID userId, UUID friendUserId, UUID initiatorUserId) {
        Friendship friendship = new Friendship();
        friendship.setUserId(userId);
        friendship.setFriendUserId(friendUserId);
        friendship.setStatus(FriendshipStatus.ACCEPTED);
        friendship.setInitiatorUserId(initiatorUserId);
        try {
            friendshipRepository.save(friendship);
        } catch (DataIntegrityViolationException e) {
            log.debug("Friendship already exists (unique constraint): userId={}, friendUserId={}",
                    userId, friendUserId);
        }
    }
}
