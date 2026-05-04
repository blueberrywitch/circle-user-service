package ru.circle.user.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.circle.user.entity.Friendship;
import ru.circle.user.enums.FriendshipStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FriendshipRepository extends JpaRepository<Friendship, UUID> {

    Optional<Friendship> findByUserIdAndFriendUserId(UUID userId, UUID friendUserId);

    boolean existsByUserIdAndFriendUserId(UUID userId, UUID friendUserId);

    Page<Friendship> findAllByUserIdAndStatus(UUID userId, FriendshipStatus status, Pageable pageable);

    @Query("""
            SELECT f FROM Friendship f
            WHERE f.friendUserId = :userId AND f.status = 'PENDING'
            """)
    Page<Friendship> findIncomingRequests(@Param("userId") UUID userId, Pageable pageable);

    @Query("""
            SELECT f FROM Friendship f
            WHERE f.userId = :userId AND f.status = 'PENDING' AND f.initiatorUserId = :userId
            """)
    Page<Friendship> findOutgoingRequests(@Param("userId") UUID userId, Pageable pageable);

    @Query("SELECT f.friendUserId FROM Friendship f WHERE f.userId = :userId AND f.status = 'ACCEPTED'")
    List<UUID> findAcceptedFriendUserIds(@Param("userId") UUID userId);

    Optional<Friendship> findByIdAndFriendUserId(UUID friendshipId, UUID friendUserId);

    void deleteByUserIdAndFriendUserId(UUID userId, UUID friendUserId);
}
