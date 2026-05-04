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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.circle.common.dto.PageResponse;
import ru.circle.common.security.UserPrincipal;
import ru.circle.user.dto.request.FriendRequestDto;
import ru.circle.user.dto.response.FriendResponse;
import ru.circle.user.dto.response.FriendshipRequestResponse;
import ru.circle.user.service.FriendshipService;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/friends")
@RequiredArgsConstructor
@Tag(name = "Friendship", description = "Friend requests and friendship management")
public class FriendshipController {

    private final FriendshipService friendshipService;

    @PostMapping("/request")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Send friend request")
    public FriendshipRequestResponse sendRequest(@AuthenticationPrincipal UserPrincipal principal,
                                                  @Valid @RequestBody FriendRequestDto request) {
        return friendshipService.sendRequest(principal.getUserId(), request);
    }

    @PostMapping("/request/{friendshipId}/accept")
    @Operation(summary = "Accept friend request")
    public void acceptRequest(@AuthenticationPrincipal UserPrincipal principal,
                              @PathVariable UUID friendshipId) {
        friendshipService.acceptRequest(principal.getUserId(), friendshipId);
    }

    @PostMapping("/request/{friendshipId}/decline")
    @Operation(summary = "Decline friend request")
    public void declineRequest(@AuthenticationPrincipal UserPrincipal principal,
                               @PathVariable UUID friendshipId) {
        friendshipService.declineRequest(principal.getUserId(), friendshipId);
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove friend")
    public void removeFriend(@AuthenticationPrincipal UserPrincipal principal,
                             @PathVariable UUID userId) {
        friendshipService.removeFriend(principal.getUserId(), userId);
    }

    @GetMapping
    @Operation(summary = "Get friends list")
    public PageResponse<FriendResponse> getFriends(@AuthenticationPrincipal UserPrincipal principal,
                                                    Pageable pageable) {
        return friendshipService.getFriends(principal.getUserId(), pageable);
    }

    @GetMapping("/requests/incoming")
    @Operation(summary = "Get incoming friend requests")
    public PageResponse<FriendshipRequestResponse> getIncoming(@AuthenticationPrincipal UserPrincipal principal,
                                                                Pageable pageable) {
        return friendshipService.getIncomingRequests(principal.getUserId(), pageable);
    }

    @GetMapping("/requests/outgoing")
    @Operation(summary = "Get outgoing friend requests")
    public PageResponse<FriendshipRequestResponse> getOutgoing(@AuthenticationPrincipal UserPrincipal principal,
                                                                Pageable pageable) {
        return friendshipService.getOutgoingRequests(principal.getUserId(), pageable);
    }
}
