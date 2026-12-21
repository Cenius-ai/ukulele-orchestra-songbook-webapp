package club.ukulele.songbook.model;

/** The two ukulele tunings the songbook renders shapes for. */
public enum Tuning {
    GCEA("GCEA · High-G", new String[]{"G", "C", "E", "A"}),
    BARITONE("Baritone · DGBE", new String[]{"D", "G", "B", "E"});

    private final String label;
    private final String[] openStrings;

    Tuning(String label, String[] openStrings) {
        this.label = label;
        this.openStrings = openStrings;
    }

    public String getLabel() {
        return label;
    }

    public String[] getOpenStrings() {
        return openStrings.clone();
    }

    public static boolean isKnown(String value) {
        return GCEA.name().equals(value) || BARITONE.name().equals(value);
    }
}
