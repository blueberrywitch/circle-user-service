package ru.circle.user.dto.response;

import ru.circle.user.enums.FriendshipStatus;

import java.util.UUID;

public record UserSearchResponse(
        UUID id,
        String username,
        String displayName,
        String avatarUrl,
        FriendshipStatus friendshipStatus
) {}
