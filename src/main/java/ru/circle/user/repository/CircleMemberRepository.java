package ru.circle.user.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.circle.user.entity.CircleMember;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CircleMemberRepository extends JpaRepository<CircleMember, UUID> {

    boolean existsByCircleIdAndFriendUserId(UUID circleId, UUID friendUserId);

    Optional<CircleMember> findByCircleIdAndFriendUserId(UUID circleId, UUID friendUserId);

    Page<CircleMember> findAllByCircleId(UUID circleId, Pageable pageable);

    @Query("SELECT cm.friendUserId FROM CircleMember cm WHERE cm.circle.id = :circleId")
    List<UUID> findFriendUserIdsByCircleId(@Param("circleId") UUID circleId);

    @org.springframework.data.jpa.repository.Modifying
    @Query("""
            DELETE FROM CircleMember cm
            WHERE cm.friendUserId = :friendUserId
              AND cm.circle.id IN (SELECT c.id FROM Circle c WHERE c.owner.id = :ownerUserId)
            """)
    int deleteAllByOwnerAndFriend(@Param("ownerUserId") UUID ownerUserId,
                                  @Param("friendUserId") UUID friendUserId);

    @Query("""
            SELECT c.name FROM Circle c
            JOIN CircleMember cm ON cm.circle.id = c.id
            WHERE c.owner.id = :ownerId AND cm.friendUserId = :friendUserId
            """)
    List<String> findCircleNamesByOwnerAndFriend(@Param("ownerId") UUID ownerId,
                                                 @Param("friendUserId") UUID friendUserId);
}
