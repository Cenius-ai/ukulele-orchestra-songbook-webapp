package club.ukulele.songbook.validation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Key arithmetic shared by the song library, the key-change stepper and the setlist detail
 * payload. Everything is expressed on the chromatic scale so a +2 shift on G always reads back
 * as A, both in the API and (with the mirror of this table) in the browser.
 */
public final class SongKeys {

    private static final String[] SHARP_SCALE = {"C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"};

    private static final Map<String, Integer> SEMITONES = buildSemitones();

    /** Keys offered in the editor, spelled the way ukulele players usually write them. */
    private static final List<String> SELECTABLE = List.of(
            "C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B");

    private SongKeys() {
    }

    private static Map<String, Integer> buildSemitones() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("C", 0);
        map.put("C#", 1);
        map.put("Db", 1);
        map.put("D", 2);
        map.put("D#", 3);
        map.put("Eb", 3);
        map.put("E", 4);
        map.put("Fb", 4);
        map.put("E#", 5);
        map.put("F", 5);
        map.put("F#", 6);
        map.put("Gb", 6);
        map.put("G", 7);
        map.put("G#", 8);
        map.put("Ab", 8);
        map.put("A", 9);
        map.put("A#", 10);
        map.put("Bb", 10);
        map.put("B", 11);
        map.put("Cb", 11);
        map.put("B#", 0);
        return Map.copyOf(map);
    }

    public static List<String> selectableKeys() {
        return SELECTABLE;
    }

    public static boolean isKnownKey(String key) {
        return key != null && SEMITONES.containsKey(key.trim());
    }

    public static String normalizeKey(String key) {
        return key == null ? null : key.trim();
    }

    /** Transpose a key name by a number of semitones, wrapping within the octave. */
    public static String transpose(String key, int semitones) {
        Integer index = SEMITONES.get(normalizeKey(key));
        if (index == null) {
            return key;
        }
        int shifted = Math.floorMod(index + semitones, 12);
        return SHARP_SCALE[shifted];
    }

    /** Transpose a chord token such as {@code F#m7} or {@code C/G}, leaving the quality intact. */
    public static String transposeChord(String chord, int semitones) {
        if (chord == null || semitones == 0) {
            return chord;
        }
        String token = chord.trim();
        int rootLength = rootLength(token);
        if (rootLength == 0) {
            return token;
        }
        String root = token.substring(0, rootLength);
        String rest = token.substring(rootLength);
        return transpose(root, semitones) + transposeSlashBass(rest, semitones);
    }

    private static String transposeSlashBass(String rest, int semitones) {
        int slash = rest.indexOf('/');
        if (slash < 0) {
            return rest;
        }
        String bass = rest.substring(slash + 1);
        return rest.substring(0, slash + 1) + transpose(bass, semitones);
    }

    private static int rootLength(String token) {
        if (token.isEmpty()) {
            return 0;
        }
        char letter = Character.toUpperCase(token.charAt(0));
        if (letter < 'A' || letter > 'G') {
            return 0;
        }
        if (token.length() > 1) {
            char accidental = token.charAt(1);
            if (accidental == '#' || accidental == 'b') {
                return 2;
            }
        }
        return 1;
    }

    /** Distinct chord tokens in first-seen order, used for the chord legend and card counts. */
    public static List<String> distinctChordTokens(String sheetBody) {
        if (sheetBody == null || sheetBody.isBlank()) {
            return List.of();
        }
        List<String> found = new ArrayList<>();
        int open = sheetBody.indexOf('[');
        while (open >= 0) {
            int close = sheetBody.indexOf(']', open + 1);
            if (close < 0) {
                break;
            }
            String token = sheetBody.substring(open + 1, close).trim();
            boolean alreadySeen = found.stream().anyMatch(existing -> existing.equalsIgnoreCase(token));
            if (!token.isEmpty() && !alreadySeen) {
                found.add(token);
            }
            open = sheetBody.indexOf('[', close + 1);
        }
        return found;
    }
}
