package club.ukulele.songbook.dto;

import io.micronaut.serde.annotation.Serdeable;

import java.util.List;

/** Request and response payloads for song sheets. */
public final class SongDtos {

    private SongDtos() {
    }

    @Serdeable
    public record SongRequest(String title, String artist, String originalKey, String sheetBody,
                              String strummingPattern, Integer tempoBpm) {
    }

    @Serdeable
    public record SongSummary(String id, String title, String artist, String originalKey, int chordCount,
                              String strummingPattern, int tempoBpm, String updatedAt) {
    }

    @Serdeable
    public record SongResponse(String id, String title, String artist, String originalKey, String sheetBody,
                               String strummingPattern, int tempoBpm, List<String> chords,
                               String createdAt, String updatedAt) {
    }
}
