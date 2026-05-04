package ru.circle.user.config;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@Getter
@ConfigurationProperties(prefix = "circle")
public class UserStorageProperties {

    private final String storageEndpoint;
    private final String storageAccessKey;
    private final String storageSecretKey;
    private final String storageBucket;
    private final String storageRegion;
    private final String storagePublicEndpoint;
    private final long maxPhotoSizeBytes;

    public UserStorageProperties(
            String storageEndpoint,
            String storageAccessKey,
            String storageSecretKey,
            String storageBucket,
            @DefaultValue("us-east-1") String storageRegion,
            String storagePublicEndpoint,
            @DefaultValue("5242880") long maxPhotoSizeBytes
    ) {
        this.storageEndpoint = storageEndpoint;
        this.storageAccessKey = storageAccessKey;
        this.storageSecretKey = storageSecretKey;
        this.storageBucket = storageBucket;
        this.storageRegion = storageRegion;
        this.storagePublicEndpoint = storagePublicEndpoint != null && !storagePublicEndpoint.isBlank()
                ? storagePublicEndpoint
                : storageEndpoint;
        this.maxPhotoSizeBytes = maxPhotoSizeBytes;
    }
}
