package club.ukulele.songbook.service;

import club.ukulele.songbook.dto.SongDtos.SongRequest;
import club.ukulele.songbook.dto.SongDtos.SongResponse;
import club.ukulele.songbook.dto.SongDtos.SongSummary;
import club.ukulele.songbook.model.SetlistItem;
import club.ukulele.songbook.model.Song;
import club.ukulele.songbook.repository.SetlistItemRepository;
import club.ukulele.songbook.repository.SongRepository;
import club.ukulele.songbook.validation.BracketNotationValidator;
import club.ukulele.songbook.validation.SongKeys;
import io.micronaut.transaction.annotation.Transactional;
import jakarta.inject.Singleton;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

/** Song sheet CRUD. Every lookup is scoped to the signed-in member. */
@Singleton
public class SongService {

    private static final Pattern STRUM_PATTERN = Pattern.compile("^[DdUuXx\\s\\-|/.·]{0,64}$");
    private static final int MIN_TEMPO = 30;
    private static final int MAX_TEMPO = 240;
    private static final int DEFAULT_TEMPO = 90;

    private final SongRepository songs;
    private final SetlistItemRepository setlistItems;

    public SongService(SongRepository songs, SetlistItemRepository setlistItems) {
        this.songs = songs;
        this.setlistItems = setlistItems;
    }

    public List<SongSummary> list(String ownerId, String query) {
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<SongSummary> summaries = new ArrayList<>();
        for (Song song : songs.findByOwnerIdOrderByUpdatedAtDesc(ownerId)) {
            if (needle.isEmpty() || matches(song, needle)) {
                summaries.add(toSummary(song));
            }
        }
        return summaries;
    }

    private boolean matches(Song song, String needle) {
        String title = song.getTitle() == null ? "" : song.getTitle().toLowerCase(Locale.ROOT);
        String artist = song.getArtist() == null ? "" : song.getArtist().toLowerCase(Locale.ROOT);
        return title.contains(needle) || artist.contains(needle);
    }

    public SongResponse get(String ownerId, String songId) {
        return toResponse(requireSong(ownerId, songId));
    }

    public Song requireSong(String ownerId, String songId) {
        return songs.findByIdAndOwnerId(songId, ownerId)
                .orElseThrow(() -> ApiException.notFound("That song isn't in your songbook."));
    }

    public SongResponse create(String ownerId, SongRequest request) {
        Song song = new Song();
        song.setId(UUID.randomUUID().toString());
        song.setOwnerId(ownerId);
        song.setCreatedAt(Instant.now());
        apply(song, request);
        return toResponse(songs.save(song));
    }

    public SongResponse update(String ownerId, String songId, SongRequest request) {
        Song song = requireSong(ownerId, songId);
        apply(song, request);
        return toResponse(songs.update(song));
    }

    @Transactional
    public void delete(String ownerId, String songId) {
        Song song = requireSong(ownerId, songId);
        List<SetlistItem> references = setlistItems.findBySongId(song.getId());
        if (!references.isEmpty()) {
            setlistItems.deleteAll(references);
        }
        songs.delete(song);
    }

    private void apply(Song song, SongRequest request) {
        ApiException.Fields fields = new ApiException.Fields();
        String title = request == null || request.title() == null ? "" : request.title().trim();
        String artist = request == null || request.artist() == null ? "" : request.artist().trim();
        String originalKey = SongKeys.normalizeKey(request == null ? null : request.originalKey());
        String sheetBody = request == null || request.sheetBody() == null ? "" : request.sheetBody();
        String strumming = request == null || request.strummingPattern() == null ? "" : request.strummingPattern().trim();
        Integer tempo = request == null ? null : request.tempoBpm();

        if (title.isEmpty()) {
            fields.add("title", "Give the song a title.");
        } else if (title.length() > 120) {
            fields.add("title", "Keep the title under 120 characters.");
        }
        if (artist.length() > 120) {
            fields.add("artist", "Keep the artist under 120 characters.");
        }
        if (originalKey == null || originalKey.isEmpty()) {
            fields.add("originalKey", "Pick the key the song is written in.");
        } else if (!SongKeys.isKnownKey(originalKey)) {
            fields.add("originalKey", "Use a key such as C, G, Eb or F#.");
        }
        String bracketError = BracketNotationValidator.validate(sheetBody);
        if (bracketError != null) {
            fields.add("sheetBody", bracketError);
        }
        if (!STRUM_PATTERN.matcher(strumming).matches()) {
            fields.add("strummingPattern", "Use D, U and X strokes, e.g. D DU UDU.");
        }
        int resolvedTempo = tempo == null ? DEFAULT_TEMPO : tempo;
        if (resolvedTempo < MIN_TEMPO || resolvedTempo > MAX_TEMPO) {
            fields.add("tempoBpm", "Tempo must be between " + MIN_TEMPO + " and " + MAX_TEMPO + " bpm.");
        }
        fields.throwIfAny("Check the highlighted fields.");

        song.setTitle(title);
        song.setArtist(artist);
        song.setOriginalKey(originalKey);
        song.setSheetBody(sheetBody);
        song.setStrummingPattern(strumming);
        song.setTempoBpm(resolvedTempo);
        song.setUpdatedAt(Instant.now());
    }

    public SongSummary toSummary(Song song) {
        return new SongSummary(song.getId(), song.getTitle(), song.getArtist(), song.getOriginalKey(),
                SongKeys.distinctChordTokens(song.getSheetBody()).size(), song.getStrummingPattern(),
                song.getTempoBpm(), song.getUpdatedAt().toString());
    }

    public SongResponse toResponse(Song song) {
        return new SongResponse(song.getId(), song.getTitle(), song.getArtist(), song.getOriginalKey(),
                song.getSheetBody(), song.getStrummingPattern(), song.getTempoBpm(),
                SongKeys.distinctChordTokens(song.getSheetBody()),
                song.getCreatedAt().toString(), song.getUpdatedAt().toString());
    }
}
