package club.ukulele.songbook.service;

import club.ukulele.songbook.dto.PreferencesDtos.TuningResponse;
import club.ukulele.songbook.model.Tuning;
import club.ukulele.songbook.model.User;
import club.ukulele.songbook.repository.UserRepository;
import jakarta.inject.Singleton;

import java.util.Map;

/** The member's instrument tuning: read on every load, changed from the app header. */
@Singleton
public class PreferencesService {

    private final UserRepository users;

    public PreferencesService(UserRepository users) {
        this.users = users;
    }

    public TuningResponse get(String memberId) {
        User member = require(memberId);
        return new TuningResponse(member.getTuning().name(), member.getTuning().getLabel());
    }

    public TuningResponse update(String memberId, String tuning) {
        User member = require(memberId);
        String requested = tuning == null ? "" : tuning.trim().toUpperCase(java.util.Locale.ROOT);
        if (!Tuning.isKnown(requested)) {
            throw ApiException.badRequest("Choose GCEA or BARITONE.",
                    Map.of("tuning", "Choose GCEA or BARITONE."));
        }
        member.setTuning(Tuning.valueOf(requested));
        users.update(member);
        return new TuningResponse(member.getTuning().name(), member.getTuning().getLabel());
    }

    private User require(String memberId) {
        return users.findById(memberId).orElseThrow(ApiException::unauthorized);
    }
}
