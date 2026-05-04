package ru.circle.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import ru.circle.common.config.RabbitMQConfig;
import ru.circle.common.event.UserFriendRegistered;
import ru.circle.common.event.UserFriendRequestSent;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishFriendRequestSent(UUID fromUserId, String fromUserName,
                                         UUID toUserId, UUID friendshipId) {
        UserFriendRequestSent event = new UserFriendRequestSent();
        event.setEventId(UUID.randomUUID());
        event.setEventType("user.friend.request.sent");
        event.setTimestamp(Instant.now());
        event.setFromUserId(fromUserId);
        event.setFromUserName(fromUserName);
        event.setToUserId(toUserId);
        event.setFriendshipId(friendshipId);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.USERS_EXCHANGE,
                RabbitMQConfig.RK_USER_FRIEND_REQUEST,
                event
        );
        log.info("Published UserFriendRequestSent: from={}, to={}", fromUserId, toUserId);
    }

    public void publishFriendRegistered(UUID newUserId, String newUserName, UUID inviterUserId) {
        UserFriendRegistered event = new UserFriendRegistered();
        event.setEventId(UUID.randomUUID());
        event.setEventType("user.friend.registered");
        event.setTimestamp(Instant.now());
        event.setNewUserId(newUserId);
        event.setNewUserName(newUserName);
        event.setInviterUserId(inviterUserId);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.USERS_EXCHANGE,
                RabbitMQConfig.RK_USER_FRIEND_REGISTERED,
                event
        );
        log.info("Published UserFriendRegistered: newUser={}, inviter={}", newUserId, inviterUserId);
    }
}
