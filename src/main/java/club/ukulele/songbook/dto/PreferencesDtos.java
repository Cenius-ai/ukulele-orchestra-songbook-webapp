package club.ukulele.songbook.dto;

import io.micronaut.serde.annotation.Serdeable;

/** Payload for the tuning preference endpoint. */
public final class PreferencesDtos {

    private PreferencesDtos() {
    }

    @Serdeable
    public record TuningRequest(String tuning) {
    }

    @Serdeable
    public record TuningResponse(String tuning, String tuningLabel) {
    }
}
