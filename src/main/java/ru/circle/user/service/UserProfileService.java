package ru.circle.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.circle.common.dto.PageResponse;
import ru.circle.common.exception.ConflictException;
import ru.circle.common.exception.NotFoundException;
import ru.circle.common.dto.internal.CreateUserProfileInternalRequest;
import ru.circle.user.dto.request.UpdateProfileRequest;
import ru.circle.user.dto.response.UserProfileResponse;
import ru.circle.user.dto.response.UserProfileShortResponse;
import ru.circle.user.dto.response.UserSearchResponse;
import ru.circle.user.entity.Circle;
import ru.circle.user.entity.UserProfile;
import ru.circle.user.enums.CircleType;
import ru.circle.user.enums.FriendshipStatus;
import ru.circle.user.mapper.UserProfileMapper;
import ru.circle.user.repository.FriendshipRepository;
import ru.circle.user.repository.UserProfileRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final FriendshipRepository friendshipRepository;
    private final UserProfileMapper userProfileMapper;

    @Transactional
    public UserProfileResponse createProfile(CreateUserProfileInternalRequest request) {
        UserProfile profile = new UserProfile();
        profile.setId(request.userId());
        profile.setUsername(generateUsername(request.displayName()));
        profile.setDisplayName(request.displayName());
        profile.setDisplayNameLower(request.displayName().toLowerCase());
        profile.setPhone(request.phone());

        createSystemCircles(profile);

        try {
            userProfileRepository.save(profile);
        } catch (DataIntegrityViolationException e) {
            profile.setUsername(generateUsername(request.displayName()));
            userProfileRepository.save(profile);
        }
        log.info("User profile created: userId={}", request.userId());
        return userProfileMapper.toResponse(profile);
    }

    @Cacheable(value = "user:profile", key = "#userId")
    public UserProfileResponse getProfile(UUID userId) {
        UserProfile profile = findActiveProfile(userId);
        return userProfileMapper.toResponse(profile);
    }

    @Transactional
    @CacheEvict(value = "user:profile", key = "#userId")
    public UserProfileResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        UserProfile profile = findActiveProfile(userId);

        if (request.username() != null && !request.username().equals(profile.getUsername())) {
            if (userProfileRepository.existsByUsername(request.username())) {
                throw new ConflictException("Username already taken");
            }
            profile.setUsername(request.username());
        }
        if (request.displayName() != null) {
            profile.setDisplayName(request.displayName());
            profile.setDisplayNameLower(request.displayName().toLowerCase());
        }
        if (request.bio() != null) {
            profile.setBio(request.bio());
        }
        if (request.defaultPrivacy() != null) {
            profile.setDefaultPrivacy(request.defaultPrivacy());
        }

        userProfileRepository.save(profile);
        log.info("User profile updated: userId={}", userId);
        return userProfileMapper.toResponse(profile);
    }

    @Transactional
    @CacheEvict(value = "user:profile", key = "#userId")
    public void deleteProfile(UUID userId) {
        UserProfile profile = findActiveProfile(userId);
        profile.setDeleted(true);
        profile.setDeletedAt(Instant.now());
        profile.setDisplayName("Deleted User");
        profile.setDisplayNameLower("deleted user");
        profile.setBio(null);
        profile.setAvatarUrl(null);
        profile.setPhone(null);
        userProfileRepository.save(profile);
        log.info("User profile deleted (soft): userId={}", userId);
    }

    public PageResponse<UserSearchResponse> search(UUID currentUserId, String query, Pageable pageable) {
        Page<UserProfile> page = userProfileRepository.search(query, pageable);
        List<UserSearchResponse> content = page.getContent().stream()
                .map(profile -> {
                    FriendshipStatus status = friendshipRepository
                            .findByUserIdAndFriendUserId(currentUserId, profile.getId())
                            .map(f -> f.getStatus())
                            .orElse(null);
                    return userProfileMapper.toSearchResponse(profile, status);
                })
                .toList();
        return PageResponse.of(content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.isLast());
    }

    public List<UserProfileShortResponse> getBatch(List<UUID> ids) {
        return userProfileRepository.findAllByIdInAndDeletedFalse(ids).stream()
                .map(userProfileMapper::toShortResponse)
                .toList();
    }

    public UserProfile findActiveProfile(UUID userId) {
        return userProfileRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
    }

    private void createSystemCircles(UserProfile profile) {
        profile.getCircles().add(buildCircle(profile, "Family", CircleType.FAMILY, 0));
        profile.getCircles().add(buildCircle(profile, "Close Friends", CircleType.CLOSE_FRIENDS, 1));
        profile.getCircles().add(buildCircle(profile, "Friends", CircleType.FRIENDS, 2));
    }

    private Circle buildCircle(UserProfile owner, String name, CircleType type, int order) {
        Circle circle = new Circle();
        circle.setOwner(owner);
        circle.setName(name);
        circle.setCircleType(type);
        circle.setSortOrder(order);
        return circle;
    }

    private String generateUsername(String displayName) {
        String source = displayName != null ? displayName : "user";
        String base = source.toLowerCase().replaceAll("[^a-z0-9]", "");
        if (base.isBlank()) {
            base = "user";
        }
        base = base.substring(0, Math.min(base.length(), 20));
        String candidate = base;
        int suffix = 1;
        while (userProfileRepository.existsByUsername(candidate) && suffix < 100) {
            candidate = base + suffix;
            suffix++;
        }
        if (userProfileRepository.existsByUsername(candidate)) {
            candidate = base + "-" + UUID.randomUUID().toString().substring(0, 8);
        }
        return candidate;
    }
}
