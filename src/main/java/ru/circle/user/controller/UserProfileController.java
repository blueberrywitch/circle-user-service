package ru.circle.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.circle.common.dto.PageResponse;
import ru.circle.common.security.UserPrincipal;
import ru.circle.user.dto.request.UpdateProfileRequest;
import ru.circle.user.dto.response.UserProfileResponse;
import ru.circle.user.dto.response.UserSearchResponse;
import ru.circle.user.service.UserProfileService;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Profile", description = "User profile management")
public class UserProfileController {

    private final UserProfileService userProfileService;

    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public UserProfileResponse getMyProfile(@AuthenticationPrincipal UserPrincipal principal) {
        return userProfileService.getProfile(principal.getUserId());
    }

    @PutMapping("/me")
    @Operation(summary = "Update current user profile")
    public UserProfileResponse updateMyProfile(@AuthenticationPrincipal UserPrincipal principal,
                                               @Valid @RequestBody UpdateProfileRequest request) {
        return userProfileService.updateProfile(principal.getUserId(), request);
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete account (GDPR)")
    public void deleteMyProfile(@AuthenticationPrincipal UserPrincipal principal) {
        userProfileService.deleteProfile(principal.getUserId());
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get user profile by ID")
    public UserProfileResponse getProfile(@PathVariable UUID userId) {
        return userProfileService.getProfile(userId);
    }

    @GetMapping("/search")
    @Operation(summary = "Search users by name, username or phone")
    public PageResponse<UserSearchResponse> search(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam String q,
            Pageable pageable) {
        return userProfileService.search(principal.getUserId(), q, pageable);
    }
}
