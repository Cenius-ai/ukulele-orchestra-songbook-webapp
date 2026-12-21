package club.ukulele.songbook;

import club.ukulele.songbook.config.EnvFile;
import club.ukulele.songbook.seed.BootSeed;
import io.micronaut.runtime.Micronaut;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Entry point for the Ukulele Orchestra Songbook.
 *
 * <p>The H2 database lives in a file under {@code ./data}. H2 does not create that directory,
 * so it is created here before Micronaut (and therefore Hibernate) touches the datasource. A local
 * {@code .env} file (written by {@code install.sh} on first run) supplies operator settings such as
 * the JWT signing key; every value has an in-code default, so the app boots without one. On a
 * brand-new install the demo songbook is seeded before the HTTP server binds, so the first request
 * can already sign in.</p>
 */
public final class Application {

    private Application() {
    }

    public static void main(String[] args) {
        EnvFile.load(Path.of(".env"));
        ensureDataDirectory();
        BootSeed.runIfDatabaseIsNew();
        Micronaut.build(args)
                .mainClass(Application.class)
                .start();
    }

    private static void ensureDataDirectory() {
        try {
            Files.createDirectories(Path.of("./data"));
        } catch (IOException e) {
            throw new UncheckedIOException("could not create the ./data directory for the H2 database", e);
        }
    }
}
