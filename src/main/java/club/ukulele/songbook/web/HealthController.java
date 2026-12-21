package club.ukulele.songbook.web;

import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Produces;

import java.util.Map;

/** Liveness endpoint; no session required. */
@Controller("/api")
@Produces(MediaType.APPLICATION_JSON)
public class HealthController {

    @Get("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }
}
