package club.ukulele.songbook.service;

import club.ukulele.songbook.dto.SetlistDtos.AddItemRequest;
import club.ukulele.songbook.dto.SetlistDtos.SetlistDetail;
import club.ukulele.songbook.dto.SetlistDtos.SetlistItemView;
import club.ukulele.songbook.dto.SetlistDtos.SetlistRequest;
import club.ukulele.songbook.dto.SetlistDtos.SetlistSummary;
import club.ukulele.songbook.dto.SetlistDtos.UpdateItemRequest;
import club.ukulele.songbook.model.Setlist;
import club.ukulele.songbook.model.SetlistItem;
import club.ukulele.songbook.model.Song;
import club.ukulele.songbook.repository.SetlistItemRepository;
import club.ukulele.songbook.repository.SetlistRepository;
import club.ukulele.songbook.repository.SongRepository;
import club.ukulele.songbook.validation.SongKeys;
import io.micronaut.transaction.annotation.Transactional;
import jakarta.inject.Singleton;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Gig setlists: creation, publishing order and the per-item key change. */
@Singleton
public class SetlistService {

    private static final int MAX_SHIFT = 6;
    private static final int MIN_SHIFT = -6;

    private final SetlistRepository setlists;
    private final SetlistItemRepository setlistItems;
    private final SongRepository songs;

    public SetlistService(SetlistRepository setlists, SetlistItemRepository setlistItems, SongRepository songs) {
        this.setlists = setlists;
        this.setlistItems = setlistItems;
        this.songs = songs;
    }

    public List<SetlistSummary> list(String ownerId) {
        List<Setlist> owned = new ArrayList<>(setlists.findByOwnerIdOrderByCreatedAtDesc(ownerId));
        owned.sort(Comparator
                .comparing((Setlist setlist) -> setlist.getGigDate() == null)
                .thenComparing(setlist -> setlist.getGigDate() == null ? "" : setlist.getGigDate())
                .thenComparing(Setlist::getCreatedAt, Comparator.reverseOrder()));
        List<SetlistSummary> summaries = new ArrayList<>();
        for (Setlist setlist : owned) {
            summaries.add(toSummary(setlist));
        }
        return summaries;
    }

    public SetlistDetail get(String ownerId, String setlistId) {
        return toDetail(requireSetlist(ownerId, setlistId));
    }

    public SetlistSummary create(String ownerId, SetlistRequest request) {
        Setlist setlist = new Setlist();
        setlist.setId(UUID.randomUUID().toString());
        setlist.setOwnerId(ownerId);
        setlist.setCreatedAt(Instant.now());
        apply(setlist, request);
        return toSummary(setlists.save(setlist));
    }

    public SetlistSummary update(String ownerId, String setlistId, SetlistRequest request) {
        Setlist setlist = requireSetlist(ownerId, setlistId);
        apply(setlist, request);
        return toSummary(setlists.update(setlist));
    }

    @Transactional
    public void delete(String ownerId, String setlistId) {
        Setlist setlist = requireSetlist(ownerId, setlistId);
        List<SetlistItem> items = setlistItems.findBySetlistIdOrderByPositionAsc(setlist.getId());
        if (!items.isEmpty()) {
            setlistItems.deleteAll(items);
        }
        setlists.delete(setlist);
    }

    @Transactional
    public SetlistDetail addItem(String ownerId, String setlistId, AddItemRequest request) {
        Setlist setlist = requireSetlist(ownerId, setlistId);
        String songId = request == null ? null : request.songId();
        if (songId == null || songId.isBlank()) {
            throw ApiException.badRequest("Pick a song to add.", Map.of("songId", "Pick a song to add."));
        }
        Song song = songs.findByIdAndOwnerId(songId, ownerId)
                .orElseThrow(() -> ApiException.notFound("That song isn't in your songbook."));
        int shift = validShift(request.semitoneShift());

        List<SetlistItem> items = setlistItems.findBySetlistIdOrderByPositionAsc(setlist.getId());
        SetlistItem item = new SetlistItem();
        item.setId(UUID.randomUUID().toString());
        item.setSetlistId(setlist.getId());
        item.setSongId(song.getId());
        item.setPosition(items.size() + 1);
        item.setSemitoneShift(shift);
        setlistItems.save(item);
        return toDetail(setlist);
    }

    @Transactional
    public SetlistDetail updateItem(String ownerId, String setlistId, String itemId, UpdateItemRequest request) {
        Setlist setlist = requireSetlist(ownerId, setlistId);
        List<SetlistItem> items = setlistItems.findBySetlistIdOrderByPositionAsc(setlist.getId());
        SetlistItem target = items.stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> ApiException.notFound("That setlist item is gone."));

        if (request != null && request.semitoneShift() != null) {
            target.setSemitoneShift(validShift(request.semitoneShift()));
            setlistItems.update(target);
        }
        if (request != null && request.move() != null && !request.move().isBlank()) {
            move(items, target, request.move().trim().toLowerCase(java.util.Locale.ROOT));
        }
        return toDetail(setlist);
    }

    @Transactional
    public SetlistDetail deleteItem(String ownerId, String setlistId, String itemId) {
        Setlist setlist = requireSetlist(ownerId, setlistId);
        List<SetlistItem> items = setlistItems.findBySetlistIdOrderByPositionAsc(setlist.getId());
        SetlistItem target = items.stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> ApiException.notFound("That setlist item is gone."));
        setlistItems.delete(target);
        items.remove(target);
        renumber(items);
        return toDetail(setlist);
    }

    private void move(List<SetlistItem> items, SetlistItem target, String direction) {
        int index = items.indexOf(target);
        int neighbour = switch (direction) {
            case "up" -> index - 1;
            case "down" -> index + 1;
            default -> throw ApiException.badRequest("Use move=up or move=down.",
                    Map.of("move", "Use move=up or move=down."));
        };
        if (neighbour < 0 || neighbour >= items.size()) {
            return;
        }
        items.set(index, items.get(neighbour));
        items.set(neighbour, target);
        renumber(items);
    }

    private void renumber(List<SetlistItem> items) {
        for (int index = 0; index < items.size(); index++) {
            SetlistItem item = items.get(index);
            if (item.getPosition() != index + 1) {
                item.setPosition(index + 1);
                setlistItems.update(item);
            }
        }
    }

    private int validShift(Integer shift) {
        int resolved = shift == null ? 0 : shift;
        if (resolved < MIN_SHIFT || resolved > MAX_SHIFT) {
            throw ApiException.badRequest("Key change must be between " + MIN_SHIFT + " and +" + MAX_SHIFT + " semitones.",
                    Map.of("semitoneShift", "Key change must be between " + MIN_SHIFT + " and +" + MAX_SHIFT + " semitones."));
        }
        return resolved;
    }

    private Setlist requireSetlist(String ownerId, String setlistId) {
        return setlists.findByIdAndOwnerId(setlistId, ownerId)
                .orElseThrow(() -> ApiException.notFound("That setlist isn't in your gig book."));
    }

    private void apply(Setlist setlist, SetlistRequest request) {
        ApiException.Fields fields = new ApiException.Fields();
        String name = request == null || request.name() == null ? "" : request.name().trim();
        String gigDate = request == null || request.gigDate() == null ? "" : request.gigDate().trim();
        String venue = request == null || request.venue() == null ? "" : request.venue().trim();
        String notes = request == null || request.notes() == null ? "" : request.notes().trim();

        if (name.isEmpty()) {
            fields.add("name", "Name the gig or set.");
        } else if (name.length() > 80) {
            fields.add("name", "Keep the name under 80 characters.");
        }
        if (!gigDate.isEmpty()) {
            try {
                LocalDate.parse(gigDate);
            } catch (DateTimeParseException invalidDate) {
                fields.add("gigDate", "Use a date in the form 2025-06-13.");
            }
        }
        if (venue.length() > 120) {
            fields.add("venue", "Keep the venue under 120 characters.");
        }
        if (notes.length() > 500) {
            fields.add("notes", "Keep the notes under 500 characters.");
        }
        fields.throwIfAny("Check the highlighted fields.");

        setlist.setName(name);
        setlist.setGigDate(gigDate.isEmpty() ? null : gigDate);
        setlist.setVenue(venue.isEmpty() ? null : venue);
        setlist.setNotes(notes.isEmpty() ? null : notes);
    }

    public SetlistSummary toSummary(Setlist setlist) {
        return new SetlistSummary(setlist.getId(), setlist.getName(), setlist.getGigDate(), setlist.getVenue(),
                setlist.getNotes(), (int) setlistItems.countBySetlistId(setlist.getId()),
                setlist.getCreatedAt().toString());
    }

    public SetlistDetail toDetail(Setlist setlist) {
        List<SetlistItem> items = setlistItems.findBySetlistIdOrderByPositionAsc(setlist.getId());
        Map<String, Song> byId = new HashMap<>();
        for (SetlistItem item : items) {
            songs.findById(item.getSongId()).ifPresent(song -> byId.put(song.getId(), song));
        }
        List<SetlistItemView> views = new ArrayList<>();
        for (SetlistItem item : items) {
            Song song = byId.get(item.getSongId());
            if (song == null) {
                continue;
            }
            views.add(new SetlistItemView(item.getId(), song.getId(), song.getTitle(), song.getArtist(),
                    song.getOriginalKey(), SongKeys.transpose(song.getOriginalKey(), item.getSemitoneShift()),
                    song.getSheetBody(), song.getStrummingPattern(), song.getTempoBpm(),
                    item.getPosition(), item.getSemitoneShift()));
        }
        return new SetlistDetail(setlist.getId(), setlist.getName(), setlist.getGigDate(), setlist.getVenue(),
                setlist.getNotes(), views.size(), views);
    }
}
