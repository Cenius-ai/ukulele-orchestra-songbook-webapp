package club.ukulele.songbook.web;

import club.ukulele.songbook.dto.PreferencesDtos.TuningRequest;
import club.ukulele.songbook.dto.PreferencesDtos.TuningResponse;
import club.ukulele.songbook.service.AuthService;
import club.ukulele.songbook.service.PreferencesService;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Produces;
import io.micronaut.http.annotation.Put;

/** The persisted GCEA / Baritone preference. */
@Controller("/api/preferences")
@Produces(MediaType.APPLICATION_JSON)
public class PreferencesController {

    private final PreferencesService preferences;
    private final AuthService auth;

    public PreferencesController(PreferencesService preferences, AuthService auth) {
        this.preferences = preferences;
        this.auth = auth;
    }

    @Get
    public TuningResponse get(HttpRequest<?> request) {
        return preferences.get(auth.requireMember(request).getId());
    }

    @Put
    public TuningResponse update(@Body TuningRequest body, HttpRequest<?> request) {
        return preferences.update(auth.requireMember(request).getId(), body == null ? null : body.tuning());
    }
}
