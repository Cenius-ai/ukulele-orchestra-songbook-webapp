package club.ukulele.songbook.seed;

import club.ukulele.songbook.config.DemoAccount;
import club.ukulele.songbook.model.Setlist;
import club.ukulele.songbook.model.SetlistItem;
import club.ukulele.songbook.model.Song;
import club.ukulele.songbook.model.Tuning;
import club.ukulele.songbook.model.User;
import club.ukulele.songbook.repository.SetlistItemRepository;
import club.ukulele.songbook.repository.SetlistRepository;
import club.ukulele.songbook.repository.SongRepository;
import club.ukulele.songbook.repository.UserRepository;
import club.ukulele.songbook.security.PasswordHasher;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Idempotent demo data. Runs on every boot and again from the standalone seed entry point:
 * each step checks before it inserts, so restarting never duplicates a member, a song or a gig.
 */
@Singleton
public class SeedService {

    private static final Logger LOG = LoggerFactory.getLogger(SeedService.class);

    private final UserRepository users;
    private final SongRepository songs;
    private final SetlistRepository setlists;
    private final SetlistItemRepository setlistItems;
    private final PasswordHasher passwordHasher;

    public SeedService(UserRepository users, SongRepository songs, SetlistRepository setlists,
                       SetlistItemRepository setlistItems, PasswordHasher passwordHasher) {
        this.users = users;
        this.songs = songs;
        this.setlists = setlists;
        this.setlistItems = setlistItems;
        this.passwordHasher = passwordHasher;
    }

    public void seed() {
        User demo = ensureMember(DemoAccount.EMAIL, DemoAccount.PASSWORD, DemoAccount.DISPLAY_NAME);
        User standard = ensureMember(DemoAccount.STANDARD_EMAIL, DemoAccount.STANDARD_PASSWORD,
                DemoAccount.STANDARD_DISPLAY_NAME);
        ensureSongbook(demo);
        ensureSongbook(standard);
        LOG.info("seed ready: members={}, songs={}, setlists={}",
                users.count(), songs.count(), setlists.count());
    }

    private User ensureMember(String email, String password, String displayName) {
        return users.findByEmail(email).orElseGet(() -> {
            User member = new User();
            member.setId(UUID.randomUUID().toString());
            member.setEmail(email);
            member.setDisplayName(displayName);
            member.setPasswordHash(passwordHasher.hash(password));
            member.setTuning(Tuning.GCEA);
            member.setCreatedAt(Instant.now());
            User saved = users.save(member);
            LOG.info("seeded demo member {}", email);
            return saved;
        });
    }

    private void ensureSongbook(User member) {
        Map<String, Song> byTitle = new LinkedHashMap<>();
        for (Song song : songs.findByOwnerIdOrderByUpdatedAtDesc(member.getId())) {
            byTitle.put(song.getTitle(), song);
        }
        if (byTitle.isEmpty()) {
            Instant created = Instant.now().minusSeconds(60L * 60 * 24 * 3);
            for (SongSeedData.SongSeed seed : SongSeedData.SONGS) {
                Song song = new Song();
                song.setId(UUID.randomUUID().toString());
                song.setOwnerId(member.getId());
                song.setTitle(seed.title());
                song.setArtist(seed.artist());
                song.setOriginalKey(seed.originalKey());
                song.setSheetBody(seed.sheetBody());
                song.setStrummingPattern(seed.strummingPattern());
                song.setTempoBpm(seed.tempoBpm());
                song.setCreatedAt(created);
                song.setUpdatedAt(created);
                byTitle.put(seed.title(), songs.save(song));
                created = created.plusSeconds(60L * 37);
            }
        }

        List<Setlist> existing = setlists.findByOwnerIdOrderByCreatedAtDesc(member.getId());
        if (!existing.isEmpty()) {
            return;
        }
        for (SetlistSeedData.SetlistSeed seed : SetlistSeedData.setlists()) {
            Setlist setlist = new Setlist();
            setlist.setId(UUID.randomUUID().toString());
            setlist.setOwnerId(member.getId());
            setlist.setName(seed.name());
            setlist.setGigDate(seed.gigDate() == null ? null : seed.gigDate().toString());
            setlist.setVenue(seed.venue());
            setlist.setNotes(seed.notes());
            setlist.setCreatedAt(Instant.now());
            Setlist savedSetlist = setlists.save(setlist);

            List<SetlistItem> items = new ArrayList<>();
            int position = 1;
            for (SetlistSeedData.SetlistSong entry : seed.songs()) {
                Song song = byTitle.get(entry.songTitle());
                if (song == null) {
                    LOG.warn("skipping unknown seeded song '{}' in setlist '{}'", entry.songTitle(), seed.name());
                    continue;
                }
                SetlistItem item = new SetlistItem();
                item.setId(UUID.randomUUID().toString());
                item.setSetlistId(savedSetlist.getId());
                item.setSongId(song.getId());
                item.setPosition(position++);
                item.setSemitoneShift(entry.semitoneShift());
                items.add(item);
            }
            if (!items.isEmpty()) {
                setlistItems.saveAll(items);
            }
        }
    }
}
