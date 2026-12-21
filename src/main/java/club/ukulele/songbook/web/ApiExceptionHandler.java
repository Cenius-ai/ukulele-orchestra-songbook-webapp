package club.ukulele.songbook.web;

import club.ukulele.songbook.service.ApiException;
import io.micronaut.context.annotation.Bean;
import io.micronaut.context.annotation.Primary;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.MediaType;
import io.micronaut.http.exceptions.HttpStatusException;
import io.micronaut.http.server.exceptions.ExceptionHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Turns failures into the one JSON error shape the UI knows how to render: a status, a safe message
 * and per-field messages. Unexpected failures are logged in full and answered generically; a
 * status-carrying failure (including an unmapped route) keeps its real status code so 404s stay 404s.
 */
@Bean
@Primary
public class ApiExceptionHandler implements ExceptionHandler<Throwable, HttpResponse<?>> {

    private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @Override
    public HttpResponse<?> handle(HttpRequest request, Throwable throwable) {
        if (throwable instanceof ApiException apiException) {
            return json(apiException.getStatus(),
                    new ApiErrors.ErrorResponse(apiException.getMessage(), apiException.getFieldErrors()));
        }
        if (throwable instanceof HttpStatusException statusException) {
            HttpStatus status = HttpStatus.valueOf(statusException.getStatus().getCode());
            return json(status, ApiErrors.ErrorResponse.of(status.getReason()));
        }
        LOG.error("unhandled failure while serving {}", request.getPath(), throwable);
        return json(HttpStatus.INTERNAL_SERVER_ERROR,
                ApiErrors.ErrorResponse.of("Something went wrong on our side."));
    }

    private HttpResponse<ApiErrors.ErrorResponse> json(HttpStatus status, ApiErrors.ErrorResponse body) {
        return HttpResponse.status(status).contentType(MediaType.APPLICATION_JSON).body(body);
    }
}
