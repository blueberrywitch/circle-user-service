package ru.circle.user.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.circle.user.dto.response.UserProfileResponse;
import ru.circle.user.dto.response.UserProfileShortResponse;
import ru.circle.user.dto.response.UserSearchResponse;
import ru.circle.user.entity.UserProfile;
import ru.circle.user.enums.FriendshipStatus;

@Mapper(componentModel = "spring")
public interface UserProfileMapper {

    UserProfileResponse toResponse(UserProfile profile);

    UserProfileShortResponse toShortResponse(UserProfile profile);

    @Mapping(target = "friendshipStatus", source = "friendshipStatus")
    @Mapping(target = "id", source = "profile.id")
    @Mapping(target = "username", source = "profile.username")
    @Mapping(target = "displayName", source = "profile.displayName")
    @Mapping(target = "avatarUrl", source = "profile.avatarUrl")
    UserSearchResponse toSearchResponse(UserProfile profile, FriendshipStatus friendshipStatus);
}
