package club.ukulele.songbook.web;

import club.ukulele.songbook.security.AuthTokens;
import club.ukulele.songbook.service.AuthService;
import io.micronaut.core.async.publisher.Publishers;
import io.micronaut.http.HttpMethod;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.MediaType;
import io.micronaut.http.MutableHttpResponse;
import io.micronaut.http.annotation.Filter;
import io.micronaut.http.filter.HttpServerFilter;
import io.micronaut.http.filter.ServerFilterChain;
import org.reactivestreams.Publisher;

import java.util.Optional;
import java.util.Set;

/**
 * Deny by default: every {@code /api/**} request needs a verified JWT — sent either as an
 * {@code Authorization: Bearer} header or in the HttpOnly session cookie — except health and the
 * three auth entry points. The resolved member id is stashed on the request so controllers never
 * have to trust anything the client sent.
 */
@Filter("/api/**")
public class ApiAuthFilter implements HttpServerFilter {

    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/api/health",
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/demo-account");

    private final AuthTokens tokens;

    public ApiAuthFilter(AuthTokens tokens) {
        this.tokens = tokens;
    }

    @Override
    public Publisher<MutableHttpResponse<?>> doFilter(HttpRequest<?> request, ServerFilterChain chain) {
        if (PUBLIC_PATHS.contains(request.getPath()) || HttpMethod.OPTIONS.equals(request.getMethod())) {
            return chain.proceed(request);
        }
        Optional<String> memberId = tokens.memberId(request);
        if (memberId.isEmpty()) {
            MutableHttpResponse<ApiErrors.ErrorResponse> denial = HttpResponse
                    .<ApiErrors.ErrorResponse>unauthorized()
                    .body(ApiErrors.ErrorResponse.of("Your session has ended. Sign in to continue."))
                    .contentType(MediaType.APPLICATION_JSON);
            return Publishers.just(denial);
        }
        request.setAttribute(AuthService.MEMBER_ATTRIBUTE, memberId.get());
        return chain.proceed(request);
    }
}
