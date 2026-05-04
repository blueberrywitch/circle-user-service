package ru.circle.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import ru.circle.user.config.UserServiceProperties;

@SpringBootApplication(scanBasePackages = {"ru.circle.user", "ru.circle.common"})
@EnableCaching
@EnableConfigurationProperties(UserServiceProperties.class)
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
