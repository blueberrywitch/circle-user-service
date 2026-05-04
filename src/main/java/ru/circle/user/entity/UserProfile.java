package ru.circle.user.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.circle.common.audit.BaseEntity;
import ru.circle.user.enums.DefaultPrivacy;
import ru.circle.user.enums.SubscriptionPlan;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_profiles", indexes = {
        @Index(name = "idx_user_profiles_username", columnList = "username", unique = true),
        @Index(name = "idx_user_profiles_phone", columnList = "phone"),
        @Index(name = "idx_user_profiles_display_name_lower", columnList = "displayNameLower")
})
@Getter
@Setter
@NoArgsConstructor
public class UserProfile extends BaseEntity {

    @Column(nullable = false, unique = true, length = 30)
    private String username;

    @Column(nullable = false, length = 100)
    private String displayName;

    @Column(nullable = false, length = 100)
    private String displayNameLower;

    @Column(length = 500)
    private String bio;

    @Column(length = 1000)
    private String avatarUrl;

    @Column(length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DefaultPrivacy defaultPrivacy = DefaultPrivacy.FRIENDS;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SubscriptionPlan subscriptionPlan = SubscriptionPlan.FREE;

    private Instant subscriptionExpiresAt;

    @Column(nullable = false)
    private boolean deleted;

    private Instant deletedAt;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<Circle> circles = new ArrayList<>();
}
