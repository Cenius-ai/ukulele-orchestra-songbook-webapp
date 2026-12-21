package club.ukulele.songbook.web;

import club.ukulele.songbook.dto.AuthDtos.LoginRequest;
import club.ukulele.songbook.dto.AuthDtos.MemberResponse;
import club.ukulele.songbook.dto.AuthDtos.MemberSession;
import club.ukulele.songbook.dto.AuthDtos.RegisterRequest;
import club.ukulele.songbook.model.User;
import club.ukulele.songbook.security.AuthTokens;
import club.ukulele.songbook.service.AuthService;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.annotation.Produces;

import java.util.Map;

/** JWT auth: sign in, create an account, sign out, and "who am I". */
@Controller("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
public class AuthController {

    private final AuthService auth;
    private final AuthTokens tokens;

    public AuthController(AuthService auth, AuthTokens tokens) {
        this.auth = auth;
        this.tokens = tokens;
    }

    @Post("/register")
    public HttpResponse<MemberSession> register(@Body RegisterRequest request) {
        User member = auth.register(request);
        return signedIn(member);
    }

    @Post("/login")
    public HttpResponse<MemberSession> login(@Body LoginRequest request) {
        User member = auth.authenticate(request == null ? null : request.email(),
                request == null ? null : request.password());
        return signedIn(member);
    }

    @Post("/logout")
    public HttpResponse<Map<String, String>> logout(HttpRequest<?> request) {
        tokens.revokeFrom(request);
        return HttpResponse.ok(Map.of("status", "signed-out")).cookie(tokens.clearedCookie());
    }

    /** The current-member endpoint: resolves the JWT from the cookie or the Bearer header. */
    @Get("/me")
    public MemberResponse me(HttpRequest<?> request) {
        return auth.toMemberResponse(auth.requireMember(request));
    }

    private HttpResponse<MemberSession> signedIn(User member) {
        String token = tokens.issue(member);
        MemberResponse profile = auth.toMemberResponse(member);
        MemberSession body = new MemberSession(profile.id(), profile.email(), profile.displayName(),
                profile.tuning(), profile.tuningLabel(), profile.createdAt(), token);
        return HttpResponse.ok(body).cookie(tokens.cookie(token));
    }
}
