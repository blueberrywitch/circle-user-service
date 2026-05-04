package ru.circle.user.dto.response;

import java.util.UUID;

public record UserProfileShortResponse(
        UUID id,
        String displayName,
        String avatarUrl
) {}
