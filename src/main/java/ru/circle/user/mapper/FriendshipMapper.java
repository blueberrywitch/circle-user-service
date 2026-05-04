package ru.circle.user.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.circle.user.dto.response.FriendResponse;
import ru.circle.user.dto.response.FriendshipRequestResponse;
import ru.circle.user.entity.Friendship;
import ru.circle.user.entity.UserProfile;

import java.util.List;

@Mapper(componentModel = "spring")
public interface FriendshipMapper {

    @Mapping(target = "userId", source = "friendship.friendUserId")
    @Mapping(target = "displayName", source = "friend.displayName")
    @Mapping(target = "avatarUrl", source = "friend.avatarUrl")
    @Mapping(target = "username", source = "friend.username")
    @Mapping(target = "circleNames", source = "circleNames")
    @Mapping(target = "friendsSince", source = "friendship.updatedAt")
    FriendResponse toFriendResponse(Friendship friendship, UserProfile friend, List<String> circleNames);

    @Mapping(target = "friendshipId", source = "friendship.id")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "displayName", source = "user.displayName")
    @Mapping(target = "avatarUrl", source = "user.avatarUrl")
    @Mapping(target = "createdAt", source = "friendship.createdAt")
    FriendshipRequestResponse toRequestResponse(Friendship friendship, UserProfile user);
}
