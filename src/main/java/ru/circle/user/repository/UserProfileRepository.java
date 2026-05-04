package ru.circle.user.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.circle.user.entity.UserProfile;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserProfileRepository extends JpaRepository<UserProfile, UUID> {

    Optional<UserProfile> findByIdAndDeletedFalse(UUID id);

    Optional<UserProfile> findByUsernameAndDeletedFalse(String username);

    boolean existsByUsername(String username);

    @Query("""
            SELECT p FROM UserProfile p
            WHERE p.deleted = false
              AND (p.displayNameLower LIKE LOWER(CONCAT('%', :query, '%'))
                   OR p.username LIKE LOWER(CONCAT('%', :query, '%'))
                   OR p.phone = :query)
            """)
    Page<UserProfile> search(@Param("query") String query, Pageable pageable);

    List<UserProfile> findAllByIdInAndDeletedFalse(List<UUID> ids);
}
