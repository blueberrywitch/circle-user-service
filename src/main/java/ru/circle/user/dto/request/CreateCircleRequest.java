package ru.circle.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCircleRequest(
        @NotBlank @Size(max = 50) String name,
        @Size(max = 10) String emoji,
        @Size(max = 1000) String photoUrl,
        @Size(max = 500) String description
) {}
