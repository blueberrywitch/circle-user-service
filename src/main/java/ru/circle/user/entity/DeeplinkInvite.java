package ru.circle.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.circle.common.audit.BaseEntity;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "deeplink_invites", indexes = {
        @Index(name = "idx_deeplink_invites_code", columnList = "code", unique = true),
        @Index(name = "idx_deeplink_invites_inviter", columnList = "inviterUserId"),
        @Index(name = "idx_deeplink_invites_expires_at", columnList = "expiresAt")
})
@Getter
@Setter
@NoArgsConstructor
public class DeeplinkInvite extends BaseEntity {

    @Column(nullable = false, unique = true, length = 32)
    private String code;

    @Column(nullable = false)
    private UUID inviterUserId;

    @Column(nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private boolean used;

    private UUID usedByUserId;

    private Instant usedAt;
}
