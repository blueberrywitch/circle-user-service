package ru.circle.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.circle.user.entity.Circle;
import ru.circle.user.enums.CircleType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CircleRepository extends JpaRepository<Circle, UUID> {

    List<Circle> findAllByOwnerIdOrderBySortOrderAsc(UUID ownerId);

    Optional<Circle> findByIdAndOwnerId(UUID circleId, UUID ownerId);

    boolean existsByOwnerIdAndName(UUID ownerId, String name);

    int countByOwnerIdAndCircleType(UUID ownerId, CircleType circleType);

    @Query("SELECT MAX(c.sortOrder) FROM Circle c WHERE c.owner.id = :ownerId")
    Optional<Integer> findMaxSortOrderByOwnerId(@Param("ownerId") UUID ownerId);
}
