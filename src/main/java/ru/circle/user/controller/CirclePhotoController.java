package ru.circle.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.circle.common.exception.UnauthorizedException;
import ru.circle.common.security.UserPrincipal;
import ru.circle.user.dto.response.CirclePhotoUploadResponse;
import ru.circle.user.service.CirclePhotoService;

@RestController
@RequestMapping("/api/v1/circles/photo")
@RequiredArgsConstructor
@Tag(name = "Circle Photo", description = "Upload circle photo")
public class CirclePhotoController {

    private final CirclePhotoService circlePhotoService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload circle photo (returns public URL)")
    public CirclePhotoUploadResponse uploadPhoto(@AuthenticationPrincipal UserPrincipal principal,
                                                 @RequestParam("file") MultipartFile file) {
        if (principal == null) {
            throw new UnauthorizedException("Authentication required");
        }
        return circlePhotoService.uploadPhoto(principal.getUserId(), file);
    }
}
