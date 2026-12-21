package club.ukulele.songbook.service;

import club.ukulele.songbook.dto.AuthDtos.MemberResponse;
import club.ukulele.songbook.dto.AuthDtos.RegisterRequest;
import club.ukulele.songbook.model.Tuning;
import club.ukulele.songbook.model.User;
import club.ukulele.songbook.repository.UserRepository;
import club.ukulele.songbook.security.PasswordHasher;
import club.ukulele.songbook.security.AuthTokens;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpStatus;
import jakarta.inject.Singleton;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/** Registration, sign-in and the session lookup every protected endpoint relies on. */
@Singleton
public class AuthService {

    /** One message for both an unknown email and a wrong password, so the form never enumerates accounts. */
    public static final String GENERIC_LOGIN_ERROR = "Email or password is incorrect.";

    public static final String MEMBER_ATTRIBUTE = "songbook.memberId";

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$");

    private final UserRepository users;
    private final PasswordHasher passwordHasher;
    private final AuthTokens tokens;

    public AuthService(UserRepository users, PasswordHasher passwordHasher, AuthTokens tokens) {
        this.users = users;
        this.passwordHasher = passwordHasher;
        this.tokens = tokens;
    }

    public User register(RegisterRequest request) {
        String email = normalizeEmail(request == null ? null : request.email());
        String password = request == null ? null : request.password();
        String displayName = request == null ? null : request.displayName();

        ApiException.Fields fields = new ApiException.Fields();
        if (email == null || email.isEmpty()) {
            fields.add("email", "Enter your email address.");
        } else if (!EMAIL_PATTERN.matcher(email).matches()) {
            fields.add("email", "That email address doesn't look right.");
        }
        if (password == null || password.isEmpty()) {
            fields.add("password", "Choose a password.");
        } else if (password.length() < 8) {
            fields.add("password", "Use at least 8 characters.");
        } else if (password.length() > 72) {
            fields.add("password", "Keep the password under 72 characters.");
        }
        String cleanName = displayName == null ? "" : displayName.trim();
        if (cleanName.length() < 2) {
            fields.add("displayName", "Tell us the name your orchestra knows you by.");
        } else if (cleanName.length() > 60) {
            fields.add("displayName", "Keep the display name under 60 characters.");
        }
        fields.throwIfAny("Check the highlighted fields.");

        if (users.existsByEmail(email)) {
            throw ApiException.badRequest("That email already has an account.",
                    java.util.Map.of("email", "That email already has an account — sign in instead."));
        }

        User member = new User();
        member.setId(UUID.randomUUID().toString());
        member.setEmail(email);
        member.setDisplayName(cleanName);
        member.setPasswordHash(passwordHasher.hash(password));
        member.setTuning(Tuning.GCEA);
        return users.save(member);
    }

    public User authenticate(String rawEmail, String password) {
        String email = normalizeEmail(rawEmail);
        if (email == null || password == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, GENERIC_LOGIN_ERROR);
        }
        Optional<User> member = users.findByEmail(email);
        if (member.isEmpty() || !passwordHasher.matches(password, member.get().getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, GENERIC_LOGIN_ERROR);
        }
        return member.get();
    }

    public Optional<User> currentUser(HttpRequest<?> request) {
        Object attribute = request.getAttribute(MEMBER_ATTRIBUTE).orElse(null);
        if (attribute instanceof String memberId) {
            return users.findById(memberId);
        }
        return tokens.memberId(request).flatMap(users::findById);
    }

    public User requireMember(HttpRequest<?> request) {
        return currentUser(request).orElseThrow(ApiException::unauthorized);
    }

    public MemberResponse toMemberResponse(User member) {
        return new MemberResponse(member.getId(), member.getEmail(), member.getDisplayName(),
                member.getTuning().name(), member.getTuning().getLabel(),
                member.getCreatedAt() == null ? "" : member.getCreatedAt().toString());
    }

    public static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
