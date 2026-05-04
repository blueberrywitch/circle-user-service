package ru.circle.user.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record FriendResponse(
        UUID userId,
        String displayName,
        String avatarUrl,
        String username,
        List<String> circleNames,
        Instant friendsSince
) {}
