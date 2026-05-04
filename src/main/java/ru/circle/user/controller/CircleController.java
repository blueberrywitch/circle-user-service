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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.circle.common.dto.PageResponse;
import ru.circle.common.security.UserPrincipal;
import ru.circle.user.dto.request.CreateCircleRequest;
import ru.circle.user.dto.request.UpdateCircleRequest;
import ru.circle.user.dto.response.CircleMemberResponse;
import ru.circle.user.dto.response.CircleResponse;
import ru.circle.user.service.CircleService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/circles")
@RequiredArgsConstructor
@Tag(name = "Circles", description = "Circle management")
public class CircleController {

    private final CircleService circleService;

    @GetMapping
    @Operation(summary = "Get all circles of current user")
    public List<CircleResponse> getMyCircles(@AuthenticationPrincipal UserPrincipal principal) {
        return circleService.getCircles(principal.getUserId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create custom circle")
    public CircleResponse createCircle(@AuthenticationPrincipal UserPrincipal principal,
                                       @Valid @RequestBody CreateCircleRequest request) {
        return circleService.createCircle(principal.getUserId(), request);
    }

    @PutMapping("/{circleId}")
    @Operation(summary = "Update circle")
    public CircleResponse updateCircle(@AuthenticationPrincipal UserPrincipal principal,
                                       @PathVariable UUID circleId,
                                       @Valid @RequestBody UpdateCircleRequest request) {
        return circleService.updateCircle(principal.getUserId(), circleId, request);
    }

    @DeleteMapping("/{circleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete custom circle")
    public void deleteCircle(@AuthenticationPrincipal UserPrincipal principal,
                             @PathVariable UUID circleId) {
        circleService.deleteCircle(principal.getUserId(), circleId);
    }

    @DeleteMapping("/{circleId}/photo")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove circle photo")
    public void deletePhoto(@AuthenticationPrincipal UserPrincipal principal,
                            @PathVariable UUID circleId) {
        circleService.deletePhoto(principal.getUserId(), circleId);
    }

    @PostMapping("/{circleId}/members")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add friend to circle")
    public void addMember(@AuthenticationPrincipal UserPrincipal principal,
                          @PathVariable UUID circleId,
                          @RequestBody UUID friendUserId) {
        circleService.addMember(principal.getUserId(), circleId, friendUserId);
    }

    @DeleteMapping("/{circleId}/members/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove friend from circle")
    public void removeMember(@AuthenticationPrincipal UserPrincipal principal,
                             @PathVariable UUID circleId,
                             @PathVariable UUID userId) {
        circleService.removeMember(principal.getUserId(), circleId, userId);
    }

    @GetMapping("/{circleId}/members")
    @Operation(summary = "Get circle members")
    public PageResponse<CircleMemberResponse> getMembers(@AuthenticationPrincipal UserPrincipal principal,
                                                          @PathVariable UUID circleId,
                                                          Pageable pageable) {
        return circleService.getMembers(principal.getUserId(), circleId, pageable);
    }
}
