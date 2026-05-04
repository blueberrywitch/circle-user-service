package ru.circle.user.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.circle.user.config.UserStorageProperties;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Component
@RequiredArgsConstructor
@Slf4j
public class CircleStorageClient {

    private final S3Client objectStorageClient;
    private final UserStorageProperties properties;

    public String uploadPhoto(String storageKey, byte[] data, String contentType) {
        PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(properties.getStorageBucket())
                .key(storageKey)
                .contentType(contentType)
                .contentLength((long) data.length)
                .build();

        objectStorageClient.putObject(putRequest, RequestBody.fromBytes(data));
        log.info("Uploaded circle photo: key={}", storageKey);
        return buildPublicUrl(storageKey);
    }

    public void deleteByUrl(String publicUrl) {
        if (publicUrl == null || publicUrl.isBlank()) {
            return;
        }
        String storageKey = extractStorageKey(publicUrl);
        if (storageKey == null) {
            log.warn("Cannot extract storage key from URL: {}", publicUrl);
            return;
        }
        try {
            DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                    .bucket(properties.getStorageBucket())
                    .key(storageKey)
                    .build();
            objectStorageClient.deleteObject(deleteRequest);
            log.info("Deleted circle photo: key={}", storageKey);
        } catch (Exception ex) {
            log.warn("Failed to delete circle photo key={}: {}", storageKey, ex.getMessage());
        }
    }

    private String buildPublicUrl(String storageKey) {
        String base = properties.getStoragePublicEndpoint();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base + "/" + properties.getStorageBucket() + "/" + storageKey;
    }

    private String extractStorageKey(String publicUrl) {
        String prefix = buildPublicUrl("");
        if (!publicUrl.startsWith(prefix)) {
            return null;
        }
        return publicUrl.substring(prefix.length());
    }
}
