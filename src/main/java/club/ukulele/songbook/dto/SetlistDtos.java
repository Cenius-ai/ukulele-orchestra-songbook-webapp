package club.ukulele.songbook.dto;

import io.micronaut.serde.annotation.Serdeable;

import java.util.List;

/** Request and response payloads for gig setlists and their items. */
public final class SetlistDtos {

    private SetlistDtos() {
    }

    @Serdeable
    public record SetlistRequest(String name, String gigDate, String venue, String notes) {
    }

    @Serdeable
    public record SetlistSummary(String id, String name, String gigDate, String venue, String notes,
                                 int itemCount, String createdAt) {
    }

    /**
     * One setlist item. It carries the song's own sheet text and original key so the detail view can
     * transpose and diagram it without a second round trip; the effective key is derived server-side.
     */
    @Serdeable
    public record SetlistItemView(String itemId, String songId, String title, String artist,
                                  String originalKey, String effectiveKey, String sheetBody,
                                  String strummingPattern, int tempoBpm, int position, int semitoneShift) {
    }

    @Serdeable
    public record SetlistDetail(String id, String name, String gigDate, String venue, String notes,
                                int itemCount, List<SetlistItemView> items) {
    }

    @Serdeable
    public record AddItemRequest(String songId, Integer semitoneShift) {
    }

    @Serdeable
    public record UpdateItemRequest(Integer semitoneShift, String move) {
    }
}
