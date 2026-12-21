package club.ukulele.songbook.web;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;

import java.util.Map;

/** The one error shape every JSON endpoint returns, so the UI can render it inline. */
public final class ApiErrors {

    private ApiErrors() {
    }

    @Serdeable
    @Introspected
    public record ErrorResponse(String message, Map<String, String> errors) {

        public static ErrorResponse of(String message) {
            return new ErrorResponse(message, Map.of());
        }
    }
}
