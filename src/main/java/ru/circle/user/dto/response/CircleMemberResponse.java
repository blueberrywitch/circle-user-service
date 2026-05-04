package ru.circle.user.dto.response;

import java.time.Instant;
import java.util.UUID;

public record CircleMemberResponse(
        UUID userId,
        String displayName,
        String avatarUrl,
        Instant addedAt
) {}
