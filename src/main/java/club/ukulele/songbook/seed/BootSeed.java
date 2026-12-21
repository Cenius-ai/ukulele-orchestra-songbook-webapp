package club.ukulele.songbook.seed;

import io.micronaut.context.ApplicationContext;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * First-run safety net: when the H2 file does not exist yet, the demo songbook is seeded in a
 * throwaway context <em>before</em> the real HTTP server binds, so the very first request can
 * already sign in. On every later boot the file is present and this is a no-op — the idempotent
 * {@link DemoDataSeeder} still runs on the normal startup event.
 */
public final class BootSeed {

    private static final Path DATABASE_FILE = Path.of("./data/songbook.mv.db");

    private BootSeed() {
    }

    public static void runIfDatabaseIsNew() {
        if (databaseExists()) {
            return;
        }
        System.out.println("[boot] no songbook database yet — seeding demo data before the server starts");
        ApplicationContext context = ApplicationContext.run(
                Map.of("micronaut.server.port", 0, "micronaut.server.host", "0.0.0.0"), "seed");
        try {
            context.getBean(SeedService.class).seed();
        } finally {
            context.stop();
        }
        System.out.println("[boot] demo songbook ready");
    }

    private static boolean databaseExists() {
        try {
            return Files.exists(DATABASE_FILE) && Files.size(DATABASE_FILE) > 0;
        } catch (IOException e) {
            throw new UncheckedIOException("could not inspect " + DATABASE_FILE, e);
        }
    }
}
