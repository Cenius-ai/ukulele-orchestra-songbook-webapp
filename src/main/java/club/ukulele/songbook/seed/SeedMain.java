package club.ukulele.songbook.seed;

import io.micronaut.context.ApplicationContext;

import java.util.Map;

/**
 * Standalone seed entry point used by {@code seed.sh}: boots the application context against the
 * same H2 file, runs the idempotent seeder and exits without holding the HTTP port.
 */
public final class SeedMain {

    private SeedMain() {
    }

    public static void main(String[] args) {
        ApplicationContext context = ApplicationContext.run(
                Map.of("micronaut.server.port", 0, "micronaut.server.host", "0.0.0.0"), "seed");
        try {
            context.getBean(SeedService.class).seed();
            System.out.println("[seed] songbook ready");
        } finally {
            context.stop();
        }
        System.exit(0);
    }
}
