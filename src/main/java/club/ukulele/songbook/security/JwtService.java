package club.ukulele.songbook.security;

import club.ukulele.songbook.config.AppSecrets;
import club.ukulele.songbook.model.User;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

/**
 * Mints and verifies the HS256 JSON Web Tokens that carry a member's identity.
 *
 * <p>The algorithm is pinned at the verifier, the issuer and expiry are checked on every request,
 * and nothing but the member id, email and a token id ever travels in the claims.</p>
 */
@Singleton
public class JwtService {

    private static final Logger LOG = LoggerFactory.getLogger(JwtService.class);

    public static final String ISSUER = "ukulele-orchestra-songbook";
    public static final String CLAIM_EMAIL = "email";
    private static final Duration LIFETIME = Duration.ofDays(7);

    public record VerifiedToken(String memberId, String tokenId, Instant expiresAt) {
    }

    private final Algorithm algorithm;
    private final JWTVerifier verifier;

    public JwtService() {
        String secret = AppSecrets.jwtSecret();
        if (AppSecrets.usingDevelopmentJwtSecret()) {
            LOG.warn("{} is not set — signing tokens with the built-in development key. "
                    + "Set it in the environment or .env before exposing this app.", AppSecrets.JWT_SECRET_ENV);
        }
        this.algorithm = Algorithm.HMAC256(secret);
        this.verifier = JWT.require(algorithm).withIssuer(ISSUER).build();
    }

    /** Issue a signed token for the member; the token id lets logout revoke exactly this token. */
    public String issue(User member) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer(ISSUER)
                .withSubject(member.getId())
                .withJWTId(UUID.randomUUID().toString())
                .withClaim(CLAIM_EMAIL, member.getEmail())
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plus(LIFETIME)))
                .sign(algorithm);
    }

    public Duration lifetime() {
        return LIFETIME;
    }

    /** Verify signature, algorithm, issuer and expiry. Never returns a token it could not verify. */
    public Optional<VerifiedToken> verify(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        try {
            DecodedJWT decoded = verifier.verify(token.trim());
            String memberId = decoded.getSubject();
            if (memberId == null || memberId.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(new VerifiedToken(memberId, decoded.getId(),
                    decoded.getExpiresAtAsInstant()));
        } catch (JWTVerificationException invalid) {
            return Optional.empty();
        }
    }
}
