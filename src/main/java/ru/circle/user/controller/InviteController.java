package ru.circle.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.circle.common.security.UserPrincipal;
import ru.circle.user.dto.response.InviteResponse;
import ru.circle.user.service.InviteService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/invites")
@RequiredArgsConstructor
@Tag(name = "Invites", description = "Deeplink invite management")
public class InviteController {

    private final InviteService inviteService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create invite link")
    public InviteResponse createInvite(@AuthenticationPrincipal UserPrincipal principal) {
        return inviteService.createInvite(principal.getUserId());
    }

    @GetMapping("/{code}")
    @Operation(summary = "Get invite info by code")
    public InviteResponse getInvite(@PathVariable String code) {
        return inviteService.getInvite(code);
    }

    @GetMapping
    @Operation(summary = "Get my invites")
    public List<InviteResponse> getMyInvites(@AuthenticationPrincipal UserPrincipal principal) {
        return inviteService.getMyInvites(principal.getUserId());
    }
}
