package ru.circle.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.circle.common.dto.internal.CreateUserProfileInternalRequest;
import ru.circle.user.dto.response.UserProfileResponse;
import ru.circle.user.dto.response.UserProfileShortResponse;
import ru.circle.user.service.CircleService;
import ru.circle.user.service.FriendshipService;
import ru.circle.user.service.UserProfileService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/internal/v1/users")
@RequiredArgsConstructor
@Tag(name = "Internal User API", description = "Internal endpoints for other services")
public class InternalUserController {

    private final UserProfileService userProfileService;
    private final CircleService circleService;
    private final FriendshipService friendshipService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create user profile on registration")
    public UserProfileResponse createProfile(@Valid @RequestBody CreateUserProfileInternalRequest request) {
        return userProfileService.createProfile(request);
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get user profile by ID (internal)")
    public UserProfileResponse getProfile(@PathVariable UUID userId) {
        return userProfileService.getProfile(userId);
    }

    @GetMapping("/batch")
    @Operation(summary = "Get batch user profiles")
    public List<UserProfileShortResponse> getBatch(@RequestParam List<UUID> ids) {
        return userProfileService.getBatch(ids);
    }

    @GetMapping("/{userId}/circles/{circleId}/members")
    @Operation(summary = "Get circle member user IDs")
    public List<UUID> getCircleMemberIds(@PathVariable UUID userId,
                                          @PathVariable UUID circleId) {
        return circleService.getMemberUserIds(userId, circleId);
    }

    @GetMapping("/{userId}/friends")
    @Operation(summary = "Get all friend user IDs")
    public List<UUID> getFriendIds(@PathVariable UUID userId) {
        return friendshipService.getFriendUserIds(userId);
    }

}
