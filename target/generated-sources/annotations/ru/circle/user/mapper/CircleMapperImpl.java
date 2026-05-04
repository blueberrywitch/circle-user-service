package ru.circle.user.mapper;

import java.time.Instant;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import ru.circle.user.dto.response.CircleMemberResponse;
import ru.circle.user.dto.response.CircleResponse;
import ru.circle.user.entity.Circle;
import ru.circle.user.entity.CircleMember;
import ru.circle.user.entity.UserProfile;
import ru.circle.user.enums.CircleType;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-04T16:15:00+0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 25 (Oracle Corporation)"
)
@Component
public class CircleMapperImpl implements CircleMapper {

    @Override
    public CircleResponse toResponse(Circle circle) {
        if ( circle == null ) {
            return null;
        }

        UUID id = null;
        String name = null;
        String emoji = null;
        String photoUrl = null;
        String description = null;
        CircleType circleType = null;
        int sortOrder = 0;

        id = circle.getId();
        name = circle.getName();
        emoji = circle.getEmoji();
        photoUrl = circle.getPhotoUrl();
        description = circle.getDescription();
        circleType = circle.getCircleType();
        sortOrder = circle.getSortOrder();

        int memberCount = circle.getMembers().size();

        CircleResponse circleResponse = new CircleResponse( id, name, emoji, photoUrl, description, circleType, memberCount, sortOrder );

        return circleResponse;
    }

    @Override
    public CircleMemberResponse toMemberResponse(CircleMember member, UserProfile friend) {
        if ( member == null && friend == null ) {
            return null;
        }

        UUID userId = null;
        Instant addedAt = null;
        if ( member != null ) {
            userId = member.getFriendUserId();
            addedAt = member.getCreatedAt();
        }
        String displayName = null;
        String avatarUrl = null;
        if ( friend != null ) {
            displayName = friend.getDisplayName();
            avatarUrl = friend.getAvatarUrl();
        }

        CircleMemberResponse circleMemberResponse = new CircleMemberResponse( userId, displayName, avatarUrl, addedAt );

        return circleMemberResponse;
    }
}
