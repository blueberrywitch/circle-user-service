package ru.circle.user.dto.request;

import jakarta.validation.constraints.Size;
import ru.circle.user.enums.DefaultPrivacy;

public record UpdateProfileRequest(
        @Size(min = 3, max = 30) String username,
        @Size(max = 100) String displayName,
        @Size(max = 500) String bio,
        DefaultPrivacy defaultPrivacy
) {}
