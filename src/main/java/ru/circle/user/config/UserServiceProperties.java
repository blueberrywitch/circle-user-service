package ru.circle.user.config;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

@Getter
@ConfigurationProperties(prefix = "circle.user")
public class UserServiceProperties {

    private final int freeCustomCircleLimit;
    private final Duration inviteExpiration;
    private final String deeplinkBaseUrl;

    public UserServiceProperties(
            @DefaultValue("3") int freeCustomCircleLimit,
            @DefaultValue("7d") Duration inviteExpiration,
            @DefaultValue("https://circle.app/invite/") String deeplinkBaseUrl
    ) {
        this.freeCustomCircleLimit = freeCustomCircleLimit;
        this.inviteExpiration = inviteExpiration;
        this.deeplinkBaseUrl = deeplinkBaseUrl;
    }
}
