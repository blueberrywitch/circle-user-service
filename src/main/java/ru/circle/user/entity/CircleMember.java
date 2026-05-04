package ru.circle.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.circle.common.audit.BaseEntity;

import java.util.UUID;

@Entity
@Table(name = "circle_members", uniqueConstraints = {
        @UniqueConstraint(name = "uq_circle_members_circle_friend", columnNames = {"circle_id", "friendUserId"})
}, indexes = {
        @Index(name = "idx_circle_members_circle_id", columnList = "circle_id"),
        @Index(name = "idx_circle_members_friend_user_id", columnList = "friendUserId")
})
@Getter
@Setter
@NoArgsConstructor
public class CircleMember extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "circle_id", nullable = false)
    private Circle circle;

    @Column(nullable = false)
    private UUID friendUserId;
}
