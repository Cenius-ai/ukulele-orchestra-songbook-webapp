package club.ukulele.songbook.dto;

import io.micronaut.serde.annotation.Serdeable;

/** Request and response payloads for the member/auth endpoints. */
public final class AuthDtos {

    private AuthDtos() {
    }

    @Serdeable
    public record LoginRequest(String email, String password) {
    }

    @Serdeable
    public record RegisterRequest(String email, String password, String displayName) {
    }

    @Serdeable
    public record MemberResponse(String id, String email, String displayName, String tuning,
                                 String tuningLabel, String createdAt) {
    }

    /**
     * Sign-in / registration response: the member plus the signed JWT. The same token is also set as
     * the HttpOnly session cookie, so a browser needs no JavaScript handling and a script client can
     * send it as {@code Authorization: Bearer}.
     */
    @Serdeable
    public record MemberSession(String id, String email, String displayName, String tuning,
                               String tuningLabel, String createdAt, String token) {
    }

    @Serdeable
    public record DemoAccountResponse(String email, String password, String displayName,
                                      String standardEmail, String standardPassword) {
    }
}
