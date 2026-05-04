package ru.circle.user.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.circle.user.dto.response.InviteResponse;
import ru.circle.user.entity.DeeplinkInvite;

@Mapper(componentModel = "spring")
public interface InviteMapper {

    @Mapping(target = "deeplink", expression = "java(baseUrl + invite.getCode())")
    InviteResponse toResponse(DeeplinkInvite invite, String baseUrl);
}
