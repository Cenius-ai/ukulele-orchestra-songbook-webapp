package club.ukulele.songbook.seed;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

/** The two gig setlists each seeded songbook starts with. */
public final class SetlistSeedData {

    private SetlistSeedData() {
    }

    /** One song in a seeded setlist: matched by title against the seeded songs, plus a key change. */
    public record SetlistSong(String songTitle, int semitoneShift) {
    }

    public record SetlistSeed(String name, LocalDate gigDate, String venue, String notes,
                              List<SetlistSong> songs) {
    }

    /** Next Friday, so the dashboard always has an upcoming gig to point at. */
    public static LocalDate nextFriday() {
        LocalDate today = LocalDate.now();
        LocalDate friday = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.FRIDAY));
        return friday.equals(today) ? friday.plusWeeks(1) : friday;
    }

    public static List<SetlistSeed> setlists() {
        return List.of(
                new SetlistSeed("Friday Club Night",
                        nextFriday(),
                        "The Bandstand, Victoria Park",
                        "Warm-up at 6:30, on at 7. Bring the clip-on tuners.",
                        List.of(
                                new SetlistSong("Rain, Rain, Go Away", 2),
                                new SetlistSong("Twinkle Twinkle Little Star", 0),
                                new SetlistSong("Amazing Grace", -1),
                                new SetlistSong("Auld Lang Syne", 0),
                                new SetlistSong("Down by the Riverside", 3))),
                new SetlistSeed("Summer Fete Set",
                        LocalDate.now().plusDays(21),
                        "Riverside Bandstand",
                        "Family-friendly half hour. Baritone players capo-free, we shift together.",
                        List.of(
                                new SetlistSong("Somewhere Over the Rainbow", 0),
                                new SetlistSong("Swing Low, Sweet Chariot", 2),
                                new SetlistSong("Aloha ʻOe", 0),
                                new SetlistSong("Down by the Riverside", -2))));
    }
}
