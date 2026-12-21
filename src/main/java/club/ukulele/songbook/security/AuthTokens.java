package club.ukulele.songbook.security;

import club.ukulele.songbook.config.AppSecrets;
import club.ukulele.songbook.model.User;
import io.micronaut.http.HttpHeaders;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.cookie.Cookie;
import io.micronaut.http.cookie.SameSite;
import jakarta.inject.Singleton;

import java.util.Optional;

/**
 * The bearer of authentication: a signed JWT minted on sign-in.
 *
 * <p>The browser receives it in an HttpOnly, SameSite=Lax cookie so page scripts can never read it,
 * and any client may also send it as {@code Authorization: Bearer <token>}. Both paths verify the
 * signature, issuer and expiry, and both honour logout revocations.</p>
 */
@Singleton
public class AuthTokens {

    public static final String COOKIE_NAME = "songbook_session";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final TokenRevocations revocations;

    public AuthTokens(JwtService jwtService, TokenRevocations revocations) {
        this.jwtService = jwtService;
        this.revocations = revocations;
    }

    public String issue(User member) {
        return jwtService.issue(member);
    }

    /** Resolve the member id from a Bearer header or the session cookie, or empty when unauthenticated. */
    public Optional<String> memberId(HttpRequest<?> request) {
        return tokenFrom(request).flatMap(this::verifyMemberId);
    }

    public Optional<String> verifyMemberId(String token) {
        return jwtService.verify(token)
                .filter(verified -> !revocations.isRevoked(verified.tokenId()))
                .map(JwtService.VerifiedToken::memberId);
    }

    public Optional<String> tokenFrom(HttpRequest<?> request) {
        String authorization = request.getHeaders().get(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            String bearer = authorization.substring(BEARER_PREFIX.length()).trim();
            if (!bearer.isEmpty()) {
                return Optional.of(bearer);
            }
        }
        return request.getCookies().findCookie(COOKIE_NAME).map(Cookie::getValue);
    }

    /** Record the presented token as signed out (its id is remembered until it would have expired). */
    public void revoke(String token) {
        jwtService.verify(token)
                .ifPresent(verified -> revocations.revoke(verified.tokenId(), verified.expiresAt()));
    }

    public void revokeFrom(HttpRequest<?> request) {
        tokenFrom(request).ifPresent(this::revoke);
    }

    public Cookie cookie(String token) {
        return Cookie.of(COOKIE_NAME, token)
                .path("/")
                .httpOnly(true)
                .sameSite(SameSite.Lax)
                .secure(Boolean.parseBoolean(AppSecrets.lookup("SONGBOOK_COOKIE_SECURE").orElse("false")))
                .maxAge(jwtService.lifetime());
    }

    public Cookie clearedCookie() {
        return Cookie.of(COOKIE_NAME, "")
                .path("/")
                .httpOnly(true)
                .sameSite(SameSite.Lax)
                .maxAge(0);
    }
}
