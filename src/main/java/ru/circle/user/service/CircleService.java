package ru.circle.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.circle.common.dto.PageResponse;
import ru.circle.common.exception.ConflictException;
import ru.circle.common.exception.ForbiddenException;
import ru.circle.common.exception.NotFoundException;
import ru.circle.common.exception.ValidationException;
import ru.circle.user.client.CircleStorageClient;
import ru.circle.user.dto.request.CreateCircleRequest;
import ru.circle.user.dto.request.UpdateCircleRequest;
import ru.circle.user.dto.response.CircleMemberResponse;
import ru.circle.user.dto.response.CircleResponse;
import ru.circle.user.entity.Circle;
import ru.circle.user.entity.CircleMember;
import ru.circle.user.entity.UserProfile;
import ru.circle.user.enums.CircleType;
import ru.circle.user.enums.SubscriptionPlan;
import ru.circle.user.mapper.CircleMapper;
import ru.circle.user.repository.CircleMemberRepository;
import ru.circle.user.repository.CircleRepository;
import ru.circle.user.repository.FriendshipRepository;
import ru.circle.user.repository.UserProfileRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CircleService {

    private static final int FREE_CUSTOM_CIRCLE_LIMIT = 3;

    private final CircleRepository circleRepository;
    private final CircleMemberRepository circleMemberRepository;
    private final UserProfileRepository userProfileRepository;
    private final FriendshipRepository friendshipRepository;
    private final CircleMapper circleMapper;
    private final CircleStorageClient storageClient;

    @Cacheable(value = "user:circles", key = "#userId")
    public List<CircleResponse> getCircles(UUID userId) {
        return circleRepository.findAllByOwnerIdOrderBySortOrderAsc(userId).stream()
                .map(circleMapper::toResponse)
                .toList();
    }

    @Transactional
    @CacheEvict(value = "user:circles", key = "#userId")
    public CircleResponse createCircle(UUID userId, CreateCircleRequest request) {
        UserProfile owner = findProfile(userId);

        if (owner.getSubscriptionPlan() == SubscriptionPlan.FREE) {
            int customCount = circleRepository.countByOwnerIdAndCircleType(userId, CircleType.CUSTOM);
            if (customCount >= FREE_CUSTOM_CIRCLE_LIMIT) {
                throw new ValidationException("Free plan allows max " + FREE_CUSTOM_CIRCLE_LIMIT + " custom circles");
            }
        }

        if (circleRepository.existsByOwnerIdAndName(userId, request.name())) {
            throw new ConflictException("Circle with this name already exists");
        }

        int nextOrder = circleRepository.findMaxSortOrderByOwnerId(userId).orElse(-1) + 1;

        Circle circle = new Circle();
        circle.setOwner(owner);
        circle.setName(request.name());
        circle.setEmoji(request.emoji());
        circle.setPhotoUrl(request.photoUrl());
        circle.setDescription(request.description());
        circle.setCircleType(CircleType.CUSTOM);
        circle.setSortOrder(nextOrder);

        circleRepository.save(circle);
        log.info("Circle created: circleId={}, userId={}", circle.getId(), userId);
        return circleMapper.toResponse(circle);
    }

    @Transactional
    @CacheEvict(value = "user:circles", key = "#userId")
    public CircleResponse updateCircle(UUID userId, UUID circleId, UpdateCircleRequest request) {
        Circle circle = findOwnedCircle(userId, circleId);

        if (request.name() != null && !request.name().equals(circle.getName())) {
            if (circleRepository.existsByOwnerIdAndName(userId, request.name())) {
                throw new ConflictException("Circle with this name already exists");
            }
            circle.setName(request.name());
        }
        if (request.emoji() != null) {
            circle.setEmoji(request.emoji());
        }
        if (request.photoUrl() != null && !request.photoUrl().equals(circle.getPhotoUrl())) {
            String oldUrl = circle.getPhotoUrl();
            circle.setPhotoUrl(request.photoUrl());
            if (oldUrl != null && !oldUrl.isBlank()) {
                storageClient.deleteByUrl(oldUrl);
            }
        }
        if (request.description() != null) {
            circle.setDescription(request.description());
        }

        circleRepository.save(circle);
        log.info("Circle updated: circleId={}", circleId);
        return circleMapper.toResponse(circle);
    }

    @Transactional
    @CacheEvict(value = "user:circles", key = "#userId")
    public void deleteCircle(UUID userId, UUID circleId) {
        Circle circle = findOwnedCircle(userId, circleId);

        if (circle.getCircleType() != CircleType.CUSTOM) {
            throw new ValidationException("Cannot delete system circle");
        }

        String photoUrl = circle.getPhotoUrl();
        circleRepository.delete(circle);
        if (photoUrl != null && !photoUrl.isBlank()) {
            storageClient.deleteByUrl(photoUrl);
        }
        log.info("Circle deleted: circleId={}", circleId);
    }

    @Transactional
    @CacheEvict(value = "user:circles", key = "#userId")
    public void deletePhoto(UUID userId, UUID circleId) {
        Circle circle = findOwnedCircle(userId, circleId);
        String oldUrl = circle.getPhotoUrl();
        if (oldUrl == null || oldUrl.isBlank()) {
            return;
        }
        circle.setPhotoUrl(null);
        circleRepository.save(circle);
        storageClient.deleteByUrl(oldUrl);
        log.info("Circle photo removed: circleId={}", circleId);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "user:circles", key = "#userId"),
            @CacheEvict(value = "user:circle:members", key = "#circleId")
    })
    public void addMember(UUID userId, UUID circleId, UUID friendUserId) {
        Circle circle = findOwnedCircle(userId, circleId);

        if (!friendshipRepository.existsByUserIdAndFriendUserId(userId, friendUserId)) {
            throw new ForbiddenException("User is not your friend");
        }

        if (circleMemberRepository.existsByCircleIdAndFriendUserId(circleId, friendUserId)) {
            throw new ConflictException("User is already a member of this circle");
        }

        CircleMember member = new CircleMember();
        member.setCircle(circle);
        member.setFriendUserId(friendUserId);
        circleMemberRepository.save(member);

        log.info("Member added to circle: circleId={}, friendUserId={}", circleId, friendUserId);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "user:circles", key = "#userId"),
            @CacheEvict(value = "user:circle:members", key = "#circleId")
    })
    public void removeMember(UUID userId, UUID circleId, UUID friendUserId) {
        findOwnedCircle(userId, circleId);

        CircleMember member = circleMemberRepository.findByCircleIdAndFriendUserId(circleId, friendUserId)
                .orElseThrow(() -> new NotFoundException("Member not found in circle"));

        circleMemberRepository.delete(member);
        log.info("Member removed from circle: circleId={}, friendUserId={}", circleId, friendUserId);
    }

    public PageResponse<CircleMemberResponse> getMembers(UUID userId, UUID circleId, Pageable pageable) {
        findOwnedCircle(userId, circleId);

        Page<CircleMember> page = circleMemberRepository.findAllByCircleId(circleId, pageable);
        List<CircleMemberResponse> content = page.getContent().stream()
                .map(cm -> {
                    UserProfile friend = userProfileRepository.findByIdAndDeletedFalse(cm.getFriendUserId())
                            .orElse(null);
                    return circleMapper.toMemberResponse(cm, friend);
                })
                .toList();

        return PageResponse.of(content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.isLast());
    }

    @Cacheable(value = "user:circle:members", key = "#circleId")
    public List<UUID> getMemberUserIds(UUID userId, UUID circleId) {
        findOwnedCircle(userId, circleId);
        return circleMemberRepository.findFriendUserIdsByCircleId(circleId);
    }

    private Circle findOwnedCircle(UUID userId, UUID circleId) {
        return circleRepository.findByIdAndOwnerId(circleId, userId)
                .orElseThrow(() -> new NotFoundException("Circle not found: " + circleId));
    }

    private UserProfile findProfile(UUID userId) {
        return userProfileRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
    }
}
