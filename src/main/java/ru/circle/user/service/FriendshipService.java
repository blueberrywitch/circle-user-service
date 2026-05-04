package ru.circle.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.circle.common.dto.PageResponse;
import ru.circle.common.exception.ConflictException;
import ru.circle.common.exception.NotFoundException;
import ru.circle.common.exception.ValidationException;
import ru.circle.user.dto.request.FriendRequestDto;
import ru.circle.user.dto.response.FriendResponse;
import ru.circle.user.dto.response.FriendshipRequestResponse;
import ru.circle.user.entity.Friendship;
import ru.circle.user.entity.UserProfile;
import ru.circle.user.enums.FriendshipStatus;
import ru.circle.user.mapper.FriendshipMapper;
import ru.circle.user.repository.CircleMemberRepository;
import ru.circle.user.repository.FriendshipRepository;
import ru.circle.user.repository.UserProfileRepository;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final UserProfileRepository userProfileRepository;
    private final CircleMemberRepository circleMemberRepository;
    private final UserEventPublisher userEventPublisher;
    private final FriendshipMapper friendshipMapper;
    private final RedissonClient redissonClient;

    @Transactional
    @CacheEvict(value = "user:friends", key = "#currentUserId")
    public FriendshipRequestResponse sendRequest(UUID currentUserId, FriendRequestDto request) {
        if (currentUserId.equals(request.targetUserId())) {
            throw new ValidationException("Cannot send friend request to yourself");
        }

        UserProfile target = userProfileRepository.findByIdAndDeletedFalse(request.targetUserId())
                .orElseThrow(() -> new NotFoundException("User not found: " + request.targetUserId()));

        String lockKey = buildFriendshipLockKey(currentUserId, request.targetUserId());
        RLock lock = redissonClient.getLock(lockKey);

        try {
            if (!lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                throw new ConflictException("Operation in progress, try again");
            }

            if (friendshipRepository.existsByUserIdAndFriendUserId(currentUserId, request.targetUserId())) {
                throw new ConflictException("Friendship or request already exists");
            }

            Friendship friendship = new Friendship();
            friendship.setUserId(currentUserId);
            friendship.setFriendUserId(request.targetUserId());
            friendship.setStatus(FriendshipStatus.PENDING);
            friendship.setInitiatorUserId(currentUserId);
            friendshipRepository.save(friendship);

            UserProfile sender = userProfileRepository.findByIdAndDeletedFalse(currentUserId)
                    .orElseThrow(() -> new NotFoundException("User not found"));

            userEventPublisher.publishFriendRequestSent(
                    currentUserId, sender.getDisplayName(), request.targetUserId(), friendship.getId()
            );

            log.info("Friend request sent: from={}, to={}", currentUserId, request.targetUserId());
            return friendshipMapper.toRequestResponse(friendship, sender);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ConflictException("Operation interrupted");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "user:friends", key = "#currentUserId"),
            @CacheEvict(value = "user:friends", key = "#result")
    })
    public UUID acceptRequest(UUID currentUserId, UUID friendshipId) {
        Friendship incoming = friendshipRepository.findByIdAndFriendUserId(friendshipId, currentUserId)
                .orElseThrow(() -> new NotFoundException("Friend request not found"));

        if (incoming.getStatus() != FriendshipStatus.PENDING) {
            throw new ValidationException("Request is not pending");
        }

        incoming.setStatus(FriendshipStatus.ACCEPTED);
        friendshipRepository.save(incoming);

        Friendship mirror = new Friendship();
        mirror.setUserId(currentUserId);
        mirror.setFriendUserId(incoming.getUserId());
        mirror.setStatus(FriendshipStatus.ACCEPTED);
        mirror.setInitiatorUserId(incoming.getInitiatorUserId());
        friendshipRepository.save(mirror);

        log.info("Friend request accepted: friendshipId={}, by={}", friendshipId, currentUserId);
        return incoming.getUserId();
    }

    @Transactional
    public void declineRequest(UUID currentUserId, UUID friendshipId) {
        Friendship incoming = friendshipRepository.findByIdAndFriendUserId(friendshipId, currentUserId)
                .orElseThrow(() -> new NotFoundException("Friend request not found"));

        if (incoming.getStatus() != FriendshipStatus.PENDING) {
            throw new ValidationException("Request is not pending");
        }

        incoming.setStatus(FriendshipStatus.DECLINED);
        friendshipRepository.save(incoming);

        log.info("Friend request declined: friendshipId={}", friendshipId);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "user:friends", key = "#currentUserId"),
            @CacheEvict(value = "user:friends", key = "#friendUserId")
    })
    public void removeFriend(UUID currentUserId, UUID friendUserId) {
        friendshipRepository.deleteByUserIdAndFriendUserId(currentUserId, friendUserId);
        friendshipRepository.deleteByUserIdAndFriendUserId(friendUserId, currentUserId);
        circleMemberRepository.deleteAllByOwnerAndFriend(currentUserId, friendUserId);
        circleMemberRepository.deleteAllByOwnerAndFriend(friendUserId, currentUserId);

        log.info("Friend removed: userId={}, friendUserId={}", currentUserId, friendUserId);
    }

    public PageResponse<FriendResponse> getFriends(UUID currentUserId, Pageable pageable) {
        Page<Friendship> page = friendshipRepository
                .findAllByUserIdAndStatus(currentUserId, FriendshipStatus.ACCEPTED, pageable);

        List<FriendResponse> content = page.getContent().stream()
                .map(f -> {
                    UserProfile friend = userProfileRepository.findByIdAndDeletedFalse(f.getFriendUserId())
                            .orElse(null);
                    List<String> circleNames = circleMemberRepository
                            .findCircleNamesByOwnerAndFriend(currentUserId, f.getFriendUserId());
                    return friendshipMapper.toFriendResponse(f, friend, circleNames);
                })
                .toList();

        return PageResponse.of(content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.isLast());
    }

    public PageResponse<FriendshipRequestResponse> getIncomingRequests(UUID currentUserId, Pageable pageable) {
        Page<Friendship> page = friendshipRepository.findIncomingRequests(currentUserId, pageable);
        List<FriendshipRequestResponse> content = page.getContent().stream()
                .map(f -> {
                    UserProfile sender = userProfileRepository.findByIdAndDeletedFalse(f.getUserId())
                            .orElse(null);
                    return friendshipMapper.toRequestResponse(f, sender);
                })
                .toList();
        return PageResponse.of(content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.isLast());
    }

    public PageResponse<FriendshipRequestResponse> getOutgoingRequests(UUID currentUserId, Pageable pageable) {
        Page<Friendship> page = friendshipRepository.findOutgoingRequests(currentUserId, pageable);
        List<FriendshipRequestResponse> content = page.getContent().stream()
                .map(f -> {
                    UserProfile target = userProfileRepository.findByIdAndDeletedFalse(f.getFriendUserId())
                            .orElse(null);
                    return friendshipMapper.toRequestResponse(f, target);
                })
                .toList();
        return PageResponse.of(content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.isLast());
    }

    @Cacheable(value = "user:friends", key = "#userId")
    public List<UUID> getFriendUserIds(UUID userId) {
        return friendshipRepository.findAcceptedFriendUserIds(userId);
    }

    private String buildFriendshipLockKey(UUID userId1, UUID userId2) {
        UUID smaller = userId1.compareTo(userId2) < 0 ? userId1 : userId2;
        UUID larger = userId1.compareTo(userId2) < 0 ? userId2 : userId1;
        return "lock:friendship:" + smaller + ":" + larger;
    }
}
