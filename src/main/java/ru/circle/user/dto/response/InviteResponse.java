package ru.circle.user.dto.response;

import java.time.Instant;

public record InviteResponse(
        String code,
        String deeplink,
        Instant expiresAt,
        boolean used
) {}
