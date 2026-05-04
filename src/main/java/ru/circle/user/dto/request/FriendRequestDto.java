package ru.circle.user.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record FriendRequestDto(
        @NotNull UUID targetUserId,
        UUID circleId
) {}
