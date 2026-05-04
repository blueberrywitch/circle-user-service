package ru.circle.user.dto.response;

import java.time.Instant;
import java.util.UUID;

public record FriendshipRequestResponse(
        UUID friendshipId,
        UUID userId,
        String displayName,
        String avatarUrl,
        Instant createdAt
) {}
