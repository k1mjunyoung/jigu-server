package server.member;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.server.resource.introspection.BadOpaqueTokenException;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;
import org.springframework.stereotype.Component;

import java.time.Instant;

/** Bearer 토큰을 member_session에서 찾는다. */
@Component
@RequiredArgsConstructor
class SessionIntrospector implements OpaqueTokenIntrospector {

    private final MemberSessionRepository sessions;

    @Override
    public OAuth2AuthenticatedPrincipal introspect(String token) {
        String hash = SessionTokens.hash(token);
        return sessions.findByTokenHashAndExpiresAtAfter(hash, Instant.now())
                .map(s -> new MemberPrincipal(s.getMember().getId(), s.getMember().getNickname(), hash))
                .orElseThrow(() -> new BadOpaqueTokenException("세션이 없거나 만료됐습니다."));
    }
}
