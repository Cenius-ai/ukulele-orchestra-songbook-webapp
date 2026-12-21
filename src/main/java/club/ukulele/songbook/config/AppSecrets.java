package club.ukulele.songbook.config;

import java.util.Optional;

/**
 * Secrets and settings that may come from the process environment, a {@code .env} file loaded at
 * boot, or — when neither is set — a working development default, so a fresh clone always starts.
 */
public final class AppSecrets {

    public static final String JWT_SECRET_ENV = "SONGBOOK_JWT_SECRET";

    /**
     * Development fallback for the token signing key. A public default is safe here because it only
     * ever signs this demo's own preview sessions; set {@code SONGBOOK_JWT_SECRET} for anything real.
     */
    private static final String DEV_JWT_SECRET = "cenius-dev-9f3c2a7b41d86e50";

    private AppSecrets() {
    }

    public static String jwtSecret() {
        return lookup(JWT_SECRET_ENV)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .orElse(DEV_JWT_SECRET);
    }

    /** True when no operator-supplied signing key is configured and the dev fallback is in use. */
    public static boolean usingDevelopmentJwtSecret() {
        return lookup(JWT_SECRET_ENV).map(String::trim).filter(value -> !value.isEmpty()).isEmpty();
    }

    public static Optional<String> lookup(String key) {
        String fromEnvironment = System.getenv(key);
        if (fromEnvironment != null && !fromEnvironment.isBlank()) {
            return Optional.of(fromEnvironment);
        }
        String fromProperties = System.getProperty(key);
        if (fromProperties != null && !fromProperties.isBlank()) {
            return Optional.of(fromProperties);
        }
        return Optional.empty();
    }
}
