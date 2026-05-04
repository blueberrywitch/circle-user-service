package ru.circle.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.circle.common.exception.ValidationException;
import ru.circle.user.client.CircleStorageClient;
import ru.circle.user.config.UserStorageProperties;
import ru.circle.user.dto.response.CirclePhotoUploadResponse;

import java.io.IOException;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CirclePhotoService {

    private static final Set<String> ALLOWED_CONTENT_TYPES =
            Set.of("image/jpeg", "image/png", "image/webp");

    private final CircleStorageClient storageClient;
    private final UserStorageProperties properties;

    public CirclePhotoUploadResponse uploadPhoto(UUID userId, MultipartFile file) {
        if (file.isEmpty()) {
            throw new ValidationException("Circle photo is empty");
        }

        if (file.getSize() > properties.getMaxPhotoSizeBytes()) {
            throw new ValidationException("Circle photo exceeds max size: "
                    + properties.getMaxPhotoSizeBytes() + " bytes");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new ValidationException("Unsupported content type: " + contentType);
        }

        String extension = switch (contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> "";
        };

        String storageKey = "circles/" + userId + "/" + UUID.randomUUID() + extension;

        byte[] data;
        try {
            data = file.getBytes();
        } catch (IOException e) {
            throw new ValidationException("Failed to read uploaded file: " + e.getMessage());
        }

        String publicUrl = storageClient.uploadPhoto(storageKey, data, contentType);
        log.info("Circle photo uploaded by userId={} key={}", userId, storageKey);
        return new CirclePhotoUploadResponse(publicUrl);
    }
}
