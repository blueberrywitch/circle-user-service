package ru.circle.user.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.circle.user.dto.response.CircleMemberResponse;
import ru.circle.user.dto.response.CircleResponse;
import ru.circle.user.entity.Circle;
import ru.circle.user.entity.CircleMember;
import ru.circle.user.entity.UserProfile;

@Mapper(componentModel = "spring")
public interface CircleMapper {

    @Mapping(target = "memberCount", expression = "java(circle.getMembers().size())")
    CircleResponse toResponse(Circle circle);

    @Mapping(target = "userId", source = "member.friendUserId")
    @Mapping(target = "displayName", source = "friend.displayName")
    @Mapping(target = "avatarUrl", source = "friend.avatarUrl")
    @Mapping(target = "addedAt", source = "member.createdAt")
    CircleMemberResponse toMemberResponse(CircleMember member, UserProfile friend);
}
