package ru.circle.user.dto.response;

import ru.circle.user.enums.CircleType;

import java.util.UUID;

public record CircleResponse(
        UUID id,
        String name,
        String emoji,
        String photoUrl,
        String description,
        CircleType circleType,
        int memberCount,
        int sortOrder
) {}
