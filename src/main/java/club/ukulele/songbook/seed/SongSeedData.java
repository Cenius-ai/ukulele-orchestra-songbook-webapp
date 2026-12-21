package club.ukulele.songbook.seed;

import java.util.List;

/** The eight songs every seeded songbook starts with. */
public final class SongSeedData {

    private SongSeedData() {
    }

    public record SongSeed(String title, String artist, String originalKey, String strummingPattern,
                           int tempoBpm, String sheetBody) {
    }

    public static final List<SongSeed> SONGS = List.of(
            new SongSeed("Somewhere Over the Rainbow",
                    "Harold Arlen & E. Y. Harburg",
                    "C", "D DU UDU", 72,
                    """
                    [C]Somewhere [Em]over the rainbow [F]way up [C]high
                    [F]Verse two is instrumental at rehearsal — [E7]watch the [Am]turnaround
                    [F]Tag the last line twice, then [G7]end on a [C]strum

                    [C]Intro and outro: [Am] [F] [G7] [C]
                    """),
            new SongSeed("Rain, Rain, Go Away",
                    "Traditional",
                    "G", "DU DU", 96,
                    """
                    [G]Rain, rain, go a[D]way,
                    Come a[G]gain another [D]day.

                    [G]Little [C]Johnny [G]wants to [D]play,
                    [G]Rain, rain, go a[D]way. [G]
                    """),
            new SongSeed("Twinkle Twinkle Little Star",
                    "Traditional",
                    "C", "D D U U", 88,
                    """
                    [C]Twinkle, twinkle, [F]little [C]star,
                    [F]How I [C]wonder [G7]what you [C]are.

                    [C]Up a[F]bove the [C]world so [F]high,
                    [C]Like a [F]diamond [G7]in the [C]sky.
                    """),
            new SongSeed("Amazing Grace",
                    "John Newton",
                    "G", "D DU", 68,
                    """
                    [G]Amazing grace, how [G7]sweet the [C]sound
                    That [G]saved a wretch like [D]me

                    I [G]once was lost, but [G7]now am [C]found
                    Was [G]blind but [D]now I [G]see
                    """),
            new SongSeed("Auld Lang Syne",
                    "Robert Burns",
                    "F", "D DU UDU", 80,
                    """
                    [F]Should auld acquaintance be for[C]got,
                    And [Dm]never brought to [Bb]mind?

                    [F]Should auld acquaintance be for[C]got,
                    And [Bb]days of [C]auld lang [F]syne?
                    """),
            new SongSeed("Swing Low, Sweet Chariot",
                    "Traditional spiritual",
                    "A", "DU UDU", 76,
                    """
                    [A]Swing low, sweet [D]chari[A]ot,
                    Comin' for to carry me [E7]home.

                    [A]Swing low, sweet [D]chari[A]ot,
                    Comin' for to [E7]carry me [A]home.
                    """),
            new SongSeed("Aloha ʻOe",
                    "Queen Liliʻuokalani",
                    "C", "D DU UDU", 70,
                    """
                    [C]Haʻaheo ka ua i [G7]na pali,
                    [C]Ke nihi aʻela i [F]ka nahele.

                    [G7]E uhai ana [C]paha i ka [Am]liko,
                    [F]Ua [G7]nani hoi [C]na pua.
                    """),
            new SongSeed("Down by the Riverside",
                    "Traditional spiritual",
                    "D", "D DU UDU", 104,
                    """
                    [D]Gonna lay down my burden
                    [A7]Down by the [D]riverside

                    [D]Gonna lay down my burden
                    [A7]Down by the [D]riverside

                    [D]Study war no [G]more
                    [D]Ain't gonna study [A7]war no [D]more
                    """));
}
