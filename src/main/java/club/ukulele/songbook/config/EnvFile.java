package club.ukulele.songbook.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Minimal {@code .env} loader so an operator (or {@code install.sh}) can supply settings such as
 * {@code SONGBOOK_JWT_SECRET} in a file next to the jar. Real environment variables always win, and
 * the app boots normally when the file is absent — every value has an in-code default.
 */
public final class EnvFile {

    private EnvFile() {
    }

    public static void load(Path file) {
        if (!Files.isRegularFile(file)) {
            return;
        }
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[config] could not read " + file.toAbsolutePath() + ": " + e.getMessage());
            return;
        }
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            int separator = line.indexOf('=');
            if (separator <= 0) {
                continue;
            }
            String key = line.substring(0, separator).trim();
            String value = line.substring(separator + 1).trim();
            if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
                value = value.substring(1, value.length() - 1);
            }
            boolean alreadyFromEnvironment = System.getenv(key) != null && !System.getenv(key).isBlank();
            if (!key.isEmpty() && !alreadyFromEnvironment && System.getProperty(key) == null) {
                System.setProperty(key, value);
            }
        }
    }
}
