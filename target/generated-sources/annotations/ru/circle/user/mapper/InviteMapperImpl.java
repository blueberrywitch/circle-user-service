package ru.circle.user.mapper;

import java.time.Instant;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import ru.circle.user.dto.response.InviteResponse;
import ru.circle.user.entity.DeeplinkInvite;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-04T16:15:00+0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 25 (Oracle Corporation)"
)
@Component
public class InviteMapperImpl implements InviteMapper {

    @Override
    public InviteResponse toResponse(DeeplinkInvite invite, String baseUrl) {
        if ( invite == null && baseUrl == null ) {
            return null;
        }

        String code = null;
        Instant expiresAt = null;
        boolean used = false;
        if ( invite != null ) {
            code = invite.getCode();
            expiresAt = invite.getExpiresAt();
            used = invite.isUsed();
        }

        String deeplink = baseUrl + invite.getCode();

        InviteResponse inviteResponse = new InviteResponse( code, deeplink, expiresAt, used );

        return inviteResponse;
    }
}
