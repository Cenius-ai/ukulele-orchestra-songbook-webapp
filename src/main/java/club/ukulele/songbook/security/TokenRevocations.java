package club.ukulele.songbook.security;

import jakarta.inject.Singleton;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tokens signed out before they expire. JWTs are stateless, so logout records the token's id here
 * (until its own expiry) and every verification checks the list — a signed-out token never works
 * again, even though its signature is still valid.
 */
@Singleton
public class TokenRevocations {

    private final Map<String, Instant> revoked = new ConcurrentHashMap<>();

    public void revoke(String tokenId, Instant expiresAt) {
        if (tokenId == null || tokenId.isBlank()) {
            return;
        }
        prune();
        revoked.put(tokenId, expiresAt == null ? Instant.now().plus(Duration.ofDays(7)) : expiresAt);
    }

    public boolean isRevoked(String tokenId) {
        if (tokenId == null || tokenId.isBlank()) {
            return false;
        }
        Instant expiresAt = revoked.get(tokenId);
        if (expiresAt == null) {
            return false;
        }
        if (expiresAt.isBefore(Instant.now())) {
            revoked.remove(tokenId);
            return false;
        }
        return true;
    }

    private void prune() {
        Instant now = Instant.now();
        revoked.entrySet().removeIf(entry -> entry.getValue().isBefore(now));
    }
}
