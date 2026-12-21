package club.ukulele.songbook.web;

import io.micronaut.http.HttpResponse;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Produces;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * Serves the single-page app shell for every client route so a hard reload of {@code /songs/…} or
 * {@code /setlists/…} lands on the app instead of a 404. The shell is read from the classpath once.
 */
@Controller
public class AppShellController {

    private final String indexHtml;

    public AppShellController() {
        this.indexHtml = readIndexHtml();
    }

    @Get(uris = {"/", "/login", "/dashboard", "/songs", "/songs/new", "/songs/{id}", "/songs/{id}/edit",
            "/setlists", "/setlists/{id}"})
    @Produces(MediaType.TEXT_HTML)
    public HttpResponse<String> shell() {
        return HttpResponse.ok(indexHtml)
                .contentType(MediaType.TEXT_HTML)
                .header("Cache-Control", "no-store");
    }

    private static String readIndexHtml() {
        try (InputStream stream = AppShellController.class.getClassLoader()
                .getResourceAsStream("public/index.html")) {
            if (stream == null) {
                throw new IllegalStateException("public/index.html is missing from the application jar");
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("could not read the app shell", e);
        }
    }
}
