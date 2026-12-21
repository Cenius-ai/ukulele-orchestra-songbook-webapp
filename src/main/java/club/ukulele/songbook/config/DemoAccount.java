package club.ukulele.songbook.config;

/**
 * The single place the demo credentials are defined.
 *
 * <p>The startup seeder creates these members and {@code GET /api/auth/demo-account} serves the
 * very same constants to the sign-in card, so the credential shown on screen can never drift from
 * the credential that actually works.</p>
 */
public final class DemoAccount {

    /** Club-flavoured demo member that owns the eight seeded songs and two gig setlists. */
    public static final String EMAIL = "demo@ukulele.club";
    public static final String PASSWORD = "strumalong";
    public static final String DISPLAY_NAME = "Ada Strummer";

    /** Platform-standard preview member, seeded with its own copy of the same songbook. */
    public static final String STANDARD_EMAIL = "cenius@cenius.ai";
    public static final String STANDARD_USERNAME = "cenius";
    public static final String STANDARD_PASSWORD = "cenius";
    public static final String STANDARD_DISPLAY_NAME = "Cenius Player";

    private DemoAccount() {
    }
}
