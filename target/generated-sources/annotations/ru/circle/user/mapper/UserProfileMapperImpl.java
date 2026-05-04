package ru.circle.user.mapper;

import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import ru.circle.user.dto.response.UserProfileResponse;
import ru.circle.user.dto.response.UserProfileShortResponse;
import ru.circle.user.dto.response.UserSearchResponse;
import ru.circle.user.entity.UserProfile;
import ru.circle.user.enums.DefaultPrivacy;
import ru.circle.user.enums.FriendshipStatus;
import ru.circle.user.enums.SubscriptionPlan;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-04T16:15:00+0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 25 (Oracle Corporation)"
)
@Component
public class UserProfileMapperImpl implements UserProfileMapper {

    @Override
    public UserProfileResponse toResponse(UserProfile profile) {
        if ( profile == null ) {
            return null;
        }

        UUID id = null;
        String username = null;
        String displayName = null;
        String bio = null;
        String avatarUrl = null;
        DefaultPrivacy defaultPrivacy = null;
        SubscriptionPlan subscriptionPlan = null;

        id = profile.getId();
        username = profile.getUsername();
        displayName = profile.getDisplayName();
        bio = profile.getBio();
        avatarUrl = profile.getAvatarUrl();
        defaultPrivacy = profile.getDefaultPrivacy();
        subscriptionPlan = profile.getSubscriptionPlan();

        UserProfileResponse userProfileResponse = new UserProfileResponse( id, username, displayName, bio, avatarUrl, defaultPrivacy, subscriptionPlan );

        return userProfileResponse;
    }

    @Override
    public UserProfileShortResponse toShortResponse(UserProfile profile) {
        if ( profile == null ) {
            return null;
        }

        UUID id = null;
        String displayName = null;
        String avatarUrl = null;

        id = profile.getId();
        displayName = profile.getDisplayName();
        avatarUrl = profile.getAvatarUrl();

        UserProfileShortResponse userProfileShortResponse = new UserProfileShortResponse( id, displayName, avatarUrl );

        return userProfileShortResponse;
    }

    @Override
    public UserSearchResponse toSearchResponse(UserProfile profile, FriendshipStatus friendshipStatus) {
        if ( profile == null && friendshipStatus == null ) {
            return null;
        }

        UUID id = null;
        String username = null;
        String displayName = null;
        String avatarUrl = null;
        if ( profile != null ) {
            id = profile.getId();
            username = profile.getUsername();
            displayName = profile.getDisplayName();
            avatarUrl = profile.getAvatarUrl();
        }
        FriendshipStatus friendshipStatus1 = null;
        friendshipStatus1 = friendshipStatus;

        UserSearchResponse userSearchResponse = new UserSearchResponse( id, username, displayName, avatarUrl, friendshipStatus1 );

        return userSearchResponse;
    }
}
