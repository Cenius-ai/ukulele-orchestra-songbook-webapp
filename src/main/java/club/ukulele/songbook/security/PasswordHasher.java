package club.ukulele.songbook.security;

import jakarta.inject.Singleton;
import org.mindrot.jbcrypt.BCrypt;

/**
 * BCrypt hashing for member passwords. The same helper is used by registration and by the
 * startup seeder, so a seeded account can always be signed into through the normal login flow.
 */
@Singleton
public class PasswordHasher {

    /** BCrypt work factor: high enough to be slow for an attacker, fast enough for a login. */
    private static final int WORK_FACTOR = 12;

    public String hash(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(WORK_FACTOR));
    }

    public boolean matches(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        try {
            return BCrypt.checkpw(rawPassword, storedHash);
        } catch (IllegalArgumentException malformedHash) {
            return false;
        }
    }
}
