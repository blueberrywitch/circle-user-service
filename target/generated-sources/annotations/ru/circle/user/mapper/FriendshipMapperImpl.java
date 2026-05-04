package ru.circle.user.mapper;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import ru.circle.user.dto.response.FriendResponse;
import ru.circle.user.dto.response.FriendshipRequestResponse;
import ru.circle.user.entity.Friendship;
import ru.circle.user.entity.UserProfile;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-04T16:15:00+0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 25 (Oracle Corporation)"
)
@Component
public class FriendshipMapperImpl implements FriendshipMapper {

    @Override
    public FriendResponse toFriendResponse(Friendship friendship, UserProfile friend, List<String> circleNames) {
        if ( friendship == null && friend == null && circleNames == null ) {
            return null;
        }

        UUID userId = null;
        Instant friendsSince = null;
        if ( friendship != null ) {
            userId = friendship.getFriendUserId();
            friendsSince = friendship.getUpdatedAt();
        }
        String displayName = null;
        String avatarUrl = null;
        String username = null;
        if ( friend != null ) {
            displayName = friend.getDisplayName();
            avatarUrl = friend.getAvatarUrl();
            username = friend.getUsername();
        }
        List<String> circleNames1 = null;
        List<String> list = circleNames;
        if ( list != null ) {
            circleNames1 = new ArrayList<String>( list );
        }

        FriendResponse friendResponse = new FriendResponse( userId, displayName, avatarUrl, username, circleNames1, friendsSince );

        return friendResponse;
    }

    @Override
    public FriendshipRequestResponse toRequestResponse(Friendship friendship, UserProfile user) {
        if ( friendship == null && user == null ) {
            return null;
        }

        UUID friendshipId = null;
        Instant createdAt = null;
        if ( friendship != null ) {
            friendshipId = friendship.getId();
            createdAt = friendship.getCreatedAt();
        }
        UUID userId = null;
        String displayName = null;
        String avatarUrl = null;
        if ( user != null ) {
            userId = user.getId();
            displayName = user.getDisplayName();
            avatarUrl = user.getAvatarUrl();
        }

        FriendshipRequestResponse friendshipRequestResponse = new FriendshipRequestResponse( friendshipId, userId, displayName, avatarUrl, createdAt );

        return friendshipRequestResponse;
    }
}
