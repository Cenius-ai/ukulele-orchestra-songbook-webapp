package club.ukulele.songbook.validation;

/**
 * Validates bracket-notation sheet text such as {@code [C]Twinkle [F]twinkle}.
 *
 * <p>Only the shape of the markup is enforced: every {@code [} needs a {@code ]}, tokens may not
 * be empty and may not nest. Whether a token names a chord we know a shape for is a rendering
 * concern — an unknown token such as {@code [H7]} still saves and renders as a "no shape" card.</p>
 */
public final class BracketNotationValidator {

    public static final int MAX_SHEET_LENGTH = 8000;
    public static final int MAX_TOKEN_LENGTH = 16;

    private BracketNotationValidator() {
    }

    /** @return null when the sheet is well formed, otherwise a message to show at the field. */
    public static String validate(String sheetBody) {
        if (sheetBody == null || sheetBody.isEmpty()) {
            return null;
        }
        if (sheetBody.length() > MAX_SHEET_LENGTH) {
            return "Sheet is too long — keep it under " + MAX_SHEET_LENGTH + " characters.";
        }
        int openAt = -1;
        for (int index = 0; index < sheetBody.length(); index++) {
            char current = sheetBody.charAt(index);
            if (current == '[') {
                if (openAt >= 0) {
                    return "Nested '[' at character " + (openAt + 1)
                            + " — close that chord before opening another.";
                }
                openAt = index;
            } else if (current == ']') {
                if (openAt < 0) {
                    return "Unexpected ']' at character " + (index + 1) + " — it has no matching '['.";
                }
                String token = sheetBody.substring(openAt + 1, index).trim();
                if (token.isEmpty()) {
                    return "Empty chord at character " + (openAt + 1) + " — write a chord name such as [C].";
                }
                if (token.length() > MAX_TOKEN_LENGTH) {
                    return "Chord '" + token + "' is longer than " + MAX_TOKEN_LENGTH + " characters.";
                }
                openAt = -1;
            }
        }
        if (openAt >= 0) {
            return "Missing ']' for the chord opened at character " + (openAt + 1) + ".";
        }
        return null;
    }
}
