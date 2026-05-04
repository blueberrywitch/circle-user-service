package ru.circle.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.circle.common.audit.BaseEntity;
import ru.circle.user.enums.FriendshipStatus;

import java.util.UUID;

@Entity
@Table(name = "friendships", uniqueConstraints = {
        @UniqueConstraint(name = "uq_friendships_pair", columnNames = {"userId", "friendUserId"})
}, indexes = {
        @Index(name = "idx_friendships_user_id", columnList = "userId"),
        @Index(name = "idx_friendships_friend_user_id", columnList = "friendUserId"),
        @Index(name = "idx_friendships_status", columnList = "userId, status")
})
@Getter
@Setter
@NoArgsConstructor
public class Friendship extends BaseEntity {

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private UUID friendUserId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FriendshipStatus status;

    @Column(nullable = false)
    private UUID initiatorUserId;
}
