package club.ukulele.songbook.service;

import io.micronaut.http.HttpStatus;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A failure the API answers with on purpose: a status, a safe human message and (for 400s) the
 * per-field messages the UI renders inline.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final transient Map<String, String> fieldErrors;

    public ApiException(HttpStatus status, String message) {
        this(status, message, Map.of());
    }

    public ApiException(HttpStatus status, String message, Map<String, String> fieldErrors) {
        super(message);
        this.status = status;
        this.fieldErrors = Map.copyOf(fieldErrors);
    }

    public static ApiException notFound(String message) {
        return new ApiException(HttpStatus.NOT_FOUND, message);
    }

    public static ApiException unauthorized() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "Sign in to continue.");
    }

    public static ApiException badRequest(String message, Map<String, String> fieldErrors) {
        return new ApiException(HttpStatus.BAD_REQUEST, message, fieldErrors);
    }

    public HttpStatus getStatus() {
        return status;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }

    /** Small helper for gathering per-field messages while validating a request body. */
    public static final class Fields {

        private final Map<String, String> errors = new LinkedHashMap<>();

        public Fields add(String field, String message) {
            errors.putIfAbsent(field, message);
            return this;
        }

        public boolean isEmpty() {
            return errors.isEmpty();
        }

        public void throwIfAny(String summary) {
            if (!errors.isEmpty()) {
                throw ApiException.badRequest(summary, errors);
            }
        }
    }
}
