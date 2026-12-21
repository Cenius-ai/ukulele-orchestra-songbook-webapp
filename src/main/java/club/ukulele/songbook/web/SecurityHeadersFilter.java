package club.ukulele.songbook.web;

import io.micronaut.core.async.publisher.Publishers;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.MutableHttpResponse;
import io.micronaut.http.annotation.Filter;
import io.micronaut.http.filter.HttpServerFilter;
import io.micronaut.http.filter.ServerFilterChain;
import org.reactivestreams.Publisher;

/**
 * Security response headers for every response.
 *
 * <p>The script policy stays strict ({@code 'self'} only — every script in this app is an external
 * ES module). Inline style attributes are allowed because the SVG diagram engine sets presentation
 * attributes at runtime, but no inline script, event handler or remote origin is ever needed.</p>
 */
@Filter("/**")
public class SecurityHeadersFilter implements HttpServerFilter {

    private static final String CONTENT_SECURITY_POLICY = String.join("; ",
            "default-src 'self'",
            "script-src 'self'",
            "style-src 'self' 'unsafe-inline'",
            "img-src 'self' data:",
            "font-src 'self'",
            "connect-src 'self'",
            "base-uri 'none'",
            "form-action 'self'",
            "frame-ancestors 'none'");

    @Override
    public Publisher<MutableHttpResponse<?>> doFilter(HttpRequest<?> request, ServerFilterChain chain) {
        return Publishers.map(chain.proceed(request), this::decorate);
    }

    private MutableHttpResponse<?> decorate(MutableHttpResponse<?> response) {
        response.header("X-Content-Type-Options", "nosniff");
        response.header("X-Frame-Options", "DENY");
        response.header("Referrer-Policy", "strict-origin-when-cross-origin");
        response.header("Content-Security-Policy", CONTENT_SECURITY_POLICY);
        return response;
    }
}
