package ru.circle.user.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.circle.common.audit.BaseEntity;
import ru.circle.user.enums.CircleType;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "circles", indexes = {
        @Index(name = "idx_circles_owner_id", columnList = "owner_id"),
        @Index(name = "idx_circles_owner_type", columnList = "owner_id, circleType")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uq_circles_owner_name", columnNames = {"owner_id", "name"})
})
@Getter
@Setter
@NoArgsConstructor
public class Circle extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private UserProfile owner;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(length = 10)
    private String emoji;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CircleType circleType;

    @Column(nullable = false)
    private int sortOrder;

    @Column(name = "photo_url", length = 1000)
    private String photoUrl;

    @Column(length = 500)
    private String description;

    @OneToMany(mappedBy = "circle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CircleMember> members = new ArrayList<>();
}
