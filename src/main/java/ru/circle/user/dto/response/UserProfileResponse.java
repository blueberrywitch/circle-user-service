package ru.circle.user.dto.response;

import ru.circle.user.enums.DefaultPrivacy;
import ru.circle.user.enums.SubscriptionPlan;

import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String username,
        String displayName,
        String bio,
        String avatarUrl,
        DefaultPrivacy defaultPrivacy,
        SubscriptionPlan subscriptionPlan
) {}
