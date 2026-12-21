package club.ukulele.songbook;

import club.ukulele.songbook.dto.SetlistDtos.SetlistDetail;
import club.ukulele.songbook.dto.SetlistDtos.SetlistSummary;
import club.ukulele.songbook.dto.SongDtos.SongResponse;
import club.ukulele.songbook.dto.SongDtos.SongSummary;
import club.ukulele.songbook.seed.SeedService;
import io.micronaut.core.type.Argument;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.BlockingHttpClient;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.http.cookie.Cookie;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end checks over the real HTTP API: auth, ownership scoping, song CRUD and the
 * setlist key-change contract. Runs against an in-memory H2 database seeded by the app itself.
 */
@MicronautTest(environments = "test")
class SongbookApiTest {

    private static final String DEMO_EMAIL = "demo@ukulele.club";
    private static final String DEMO_PASSWORD = "strumalong";

    @Inject
    @Client("/")
    HttpClient httpClient;

    @Inject
    SeedService seedService;

    private BlockingHttpClient client;

    @BeforeEach
    void setUp() {
        client = httpClient.toBlocking();
        seedService.seed();
    }

    private Cookie login(String email, String password) {
        HttpResponse<Map<String, Object>> response = client.exchange(
                HttpRequest.POST("/api/auth/login", Map.of("email", email, "password", password)),
                Argument.mapOf(String.class, Object.class));
        assertEquals(HttpStatus.OK, response.getStatus());
        return response.getCookie("songbook_session").orElseThrow();
    }

    private Cookie registerMember(String email, String displayName) {
        HttpResponse<Map<String, Object>> response = client.exchange(
                HttpRequest.POST("/api/auth/register", Map.of(
                        "email", email, "password", "rehearsal-8", "displayName", displayName)),
                Argument.mapOf(String.class, Object.class));
        assertEquals(HttpStatus.OK, response.getStatus());
        return response.getCookie("songbook_session").orElseThrow();
    }

    private <T> HttpResponse<T> get(String path, Cookie cookie, Argument<T> type) {
        return client.exchange(HttpRequest.GET(path).cookie(cookie), type);
    }

    @Test
    void healthIsPublic() {
        Map<String, Object> body = client.retrieve(
                HttpRequest.GET("/api/health"), Argument.mapOf(String.class, Object.class));
        assertEquals("ok", body.get("status"));
    }

    @Test
    void protectedEndpointsRejectAnonymousCallers() {
        HttpClientResponseException error = assertThrows(HttpClientResponseException.class,
                () -> client.retrieve(HttpRequest.GET("/api/songs"), Argument.listOf(Object.class)));
        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatus());
    }

    @Test
    void demoAccountSignsInAndMeReturnsTheMember() {
        Cookie cookie = login(DEMO_EMAIL, DEMO_PASSWORD);
        HttpResponse<Map<String, Object>> me = client.exchange(
                HttpRequest.GET("/api/auth/me").cookie(cookie), Argument.mapOf(String.class, Object.class));
        assertEquals(HttpStatus.OK, me.getStatus());
        assertEquals(DEMO_EMAIL, me.body().get("email"));
        assertEquals("GCEA", me.body().get("tuning"));
    }

    @Test
    void wrongPasswordGivesOneGenericMessage() {
        HttpClientResponseException error = assertThrows(HttpClientResponseException.class,
                () -> client.exchange(HttpRequest.POST("/api/auth/login",
                        Map.of("email", DEMO_EMAIL, "password", "not-the-password")),
                        Argument.mapOf(String.class, Object.class)));
        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatus());
        assertTrue(error.getResponse().getBody(String.class).orElse("").contains("Email or password is incorrect"));
    }

    @Test
    void demoAccountIsServedForTheSignInCard() {
        Map<String, Object> body = client.retrieve(HttpRequest.GET("/api/auth/demo-account"),
                Argument.mapOf(String.class, Object.class));
        assertEquals(DEMO_EMAIL, body.get("email"));
        assertEquals(DEMO_PASSWORD, body.get("password"));
        assertEquals("cenius@cenius.ai", body.get("standardEmail"));
    }

    @Test
    void seededSongbookRendersForTheDemoMember() {
        Cookie cookie = login(DEMO_EMAIL, DEMO_PASSWORD);
        List<SongSummary> songs = client.retrieve(HttpRequest.GET("/api/songs").cookie(cookie),
                Argument.listOf(SongSummary.class));
        List<String> titles = songs.stream().map(SongSummary::title).toList();
        assertTrue(titles.contains("Somewhere Over the Rainbow"), "seeded tiles: " + titles);
        assertTrue(titles.containsAll(List.of("Rain, Rain, Go Away", "Twinkle Twinkle Little Star",
                "Amazing Grace", "Auld Lang Syne", "Swing Low, Sweet Chariot", "Aloha ʻOe",
                "Down by the Riverside")), "seeded titles: " + titles);

        List<SetlistSummary> setlists = client.retrieve(HttpRequest.GET("/api/setlists").cookie(cookie),
                Argument.listOf(SetlistSummary.class));
        assertTrue(setlists.stream().anyMatch(list -> "Friday Club Night".equals(list.name())));
        SetlistSummary clubNight = setlists.stream()
                .filter(list -> "Friday Club Night".equals(list.name())).findFirst().orElseThrow();
        assertEquals(5, clubNight.itemCount());
        assertNotNull(clubNight.gigDate());
    }

    @Test
    void createdSongKeepsItsBracketTextAndAppearsInSearch() {
        Cookie cookie = login(DEMO_EMAIL, DEMO_PASSWORD);
        String title = "Riptide " + System.nanoTime();
        HttpResponse<SongResponse> created = client.exchange(HttpRequest.POST("/api/songs",
                        Map.of("title", title, "artist", "Vance Joy", "originalKey", "C",
                                "sheetBody", "[C]I was scared of [G]dentists",
                                "strummingPattern", "D DU UDU", "tempoBpm", 100))
                .cookie(cookie), SongResponse.class);
        assertEquals(HttpStatus.OK, created.getStatus());

        SongResponse loaded = client.retrieve(HttpRequest.GET("/api/songs/" + created.body().id()).cookie(cookie),
                SongResponse.class);
        assertEquals("[C]I was scared of [G]dentists", loaded.sheetBody());
        assertEquals(List.of("C", "G"), loaded.chords());

        List<SongSummary> matches = client.retrieve(
                HttpRequest.GET("/api/songs?q=Riptide").cookie(cookie), Argument.listOf(SongSummary.class));
        assertTrue(matches.stream().anyMatch(song -> title.equals(song.title())));
    }

    @Test
    void blankTitleAndBrokenBracketsAreFieldErrors() {
        Cookie cookie = login(DEMO_EMAIL, DEMO_PASSWORD);

        HttpClientResponseException blankTitle = assertThrows(HttpClientResponseException.class,
                () -> client.exchange(HttpRequest.POST("/api/songs",
                                Map.of("title", "   ", "originalKey", "C"))
                        .cookie(cookie), SongResponse.class));
        assertEquals(HttpStatus.BAD_REQUEST, blankTitle.getStatus());
        assertTrue(blankTitle.getResponse().getBody(String.class).orElse("").contains("title"));

        HttpClientResponseException brokenSheet = assertThrows(HttpClientResponseException.class,
                () -> client.exchange(HttpRequest.POST("/api/songs",
                                Map.of("title", "Broken", "originalKey", "C", "sheetBody", "[C Twinkle"))
                        .cookie(cookie), SongResponse.class));
        assertEquals(HttpStatus.BAD_REQUEST, brokenSheet.getStatus());
        assertTrue(brokenSheet.getResponse().getBody(String.class).orElse("").contains("sheetBody"));
    }

    @Test
    void searchIsCaseInsensitiveAcrossTitleAndArtist() {
        Cookie cookie = login(DEMO_EMAIL, DEMO_PASSWORD);
        List<SongSummary> matches = client.retrieve(
                HttpRequest.GET("/api/songs?q=RAIN").cookie(cookie), Argument.listOf(SongSummary.class));
        assertFalse(matches.isEmpty());
        assertTrue(matches.stream().allMatch(song ->
                song.title().toLowerCase().contains("rain") || song.artist().toLowerCase().contains("rain")));
        assertTrue(matches.stream().anyMatch(song -> "Somewhere Over the Rainbow".equals(song.title())));
    }

    @Test
    void anotherMembersSongIsNotFound() {
        Cookie demo = login(DEMO_EMAIL, DEMO_PASSWORD);
        List<SongSummary> songs = client.retrieve(HttpRequest.GET("/api/songs").cookie(demo),
                Argument.listOf(SongSummary.class));
        String songId = songs.get(0).id();

        Cookie other = registerMember("ada+" + System.nanoTime() + "@club.test", "Ada Other");
        HttpClientResponseException error = assertThrows(HttpClientResponseException.class,
                () -> client.retrieve(HttpRequest.GET("/api/songs/" + songId).cookie(other), SongResponse.class));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatus());
    }

    @Test
    void tuningPreferencePersistsAndRejectsUnknownValues() {
        Cookie cookie = login(DEMO_EMAIL, DEMO_PASSWORD);
        HttpResponse<Map<String, Object>> saved = client.exchange(
                HttpRequest.PUT("/api/preferences", Map.of("tuning", "BARITONE")).cookie(cookie),
                Argument.mapOf(String.class, Object.class));
        assertEquals(HttpStatus.OK, saved.getStatus());
        assertEquals("BARITONE", saved.body().get("tuning"));

        Map<String, Object> reloaded = client.retrieve(HttpRequest.GET("/api/preferences").cookie(cookie),
                Argument.mapOf(String.class, Object.class));
        assertEquals("BARITONE", reloaded.get("tuning"));

        HttpClientResponseException rejected = assertThrows(HttpClientResponseException.class,
                () -> client.exchange(HttpRequest.PUT("/api/preferences", Map.of("tuning", "TENOR")).cookie(cookie),
                        Argument.mapOf(String.class, Object.class)));
        assertEquals(HttpStatus.BAD_REQUEST, rejected.getStatus());

        Map<String, Object> unchanged = client.retrieve(HttpRequest.GET("/api/preferences").cookie(cookie),
                Argument.mapOf(String.class, Object.class));
        assertEquals("BARITONE", unchanged.get("tuning"));

        client.exchange(HttpRequest.PUT("/api/preferences", Map.of("tuning", "GCEA")).cookie(cookie),
                Argument.mapOf(String.class, Object.class));
    }

    @Test
    void setlistItemsCarryTheSongSheetAndTransposedKey() {
        Cookie cookie = login(DEMO_EMAIL, DEMO_PASSWORD);
        List<SongSummary> songs = client.retrieve(HttpRequest.GET("/api/songs?q=Rain").cookie(cookie),
                Argument.listOf(SongSummary.class));
        SongSummary rainSong = songs.stream()
                .filter(song -> song.title().startsWith("Rain, Rain")).findFirst().orElseThrow();

        Map<String, Object> payload = new HashMap<>();
        payload.put("name", "Friday Club Night " + System.nanoTime());
        payload.put("gigDate", LocalDate.now().plusDays(7).toString());
        payload.put("venue", "The Bandstand");
        HttpResponse<SetlistSummary> created = client.exchange(HttpRequest.POST("/api/setlists", payload)
                .cookie(cookie), SetlistSummary.class);
        assertEquals(HttpStatus.OK, created.getStatus());
        assertEquals(0, created.body().itemCount());

        HttpResponse<SetlistDetail> withItem = client.exchange(HttpRequest.POST(
                        "/api/setlists/" + created.body().id() + "/items",
                        Map.of("songId", rainSong.id(), "semitoneShift", 2)).cookie(cookie),
                SetlistDetail.class);
        assertEquals(HttpStatus.OK, withItem.getStatus());

        SetlistDetail detail = client.retrieve(
                HttpRequest.GET("/api/setlists/" + created.body().id()).cookie(cookie), SetlistDetail.class);
        assertEquals(1, detail.itemCount());
        assertEquals(1, detail.items().get(0).position());
        assertEquals("G", detail.items().get(0).originalKey());
        assertEquals("A", detail.items().get(0).effectiveKey());
        assertTrue(detail.items().get(0).sheetBody().contains("[G]Rain"));
        assertNotNull(detail.items().get(0).strummingPattern());
    }

    @Test
    void deletingTheMiddleItemRenumbersTheSet() {
        Cookie cookie = login(DEMO_EMAIL, DEMO_PASSWORD);
        List<SongSummary> songs = client.retrieve(HttpRequest.GET("/api/songs").cookie(cookie),
                Argument.listOf(SongSummary.class));
        String name = "Renumber gig " + System.nanoTime();
        SetlistSummary setlist = client.exchange(HttpRequest.POST("/api/setlists",
                        Map.of("name", name, "gigDate", LocalDate.now().plusDays(3).toString()))
                .cookie(cookie), SetlistSummary.class).body();

        for (int index = 0; index < 3; index++) {
            client.exchange(HttpRequest.POST("/api/setlists/" + setlist.id() + "/items",
                    Map.of("songId", songs.get(index).id())).cookie(cookie), SetlistDetail.class);
        }
        SetlistDetail three = client.retrieve(
                HttpRequest.GET("/api/setlists/" + setlist.id()).cookie(cookie), SetlistDetail.class);
        assertEquals(3, three.items().size());

        String middleItemId = three.items().get(1).itemId();
        SetlistDetail afterDelete = client.exchange(HttpRequest.DELETE(
                "/api/setlists/" + setlist.id() + "/items/" + middleItemId).cookie(cookie), SetlistDetail.class).body();

        assertEquals(2, afterDelete.items().size());
        assertEquals(1, afterDelete.items().get(0).position());
        assertEquals(2, afterDelete.items().get(1).position());
    }

    @Test
    void movingAnItemUpReordersTheSet() {
        Cookie cookie = login(DEMO_EMAIL, DEMO_PASSWORD);
        List<SetlistSummary> setlists = client.retrieve(HttpRequest.GET("/api/setlists").cookie(cookie),
                Argument.listOf(SetlistSummary.class));
        SetlistSummary gig = setlists.stream()
                .filter(list -> "Friday Club Night".equals(list.name())).findFirst().orElseThrow();
        SetlistDetail detail = client.retrieve(
                HttpRequest.GET("/api/setlists/" + gig.id()).cookie(cookie), SetlistDetail.class);

        String firstTitle = detail.items().get(0).title();
        String secondItemId = detail.items().get(1).itemId();

        SetlistDetail moved = client.exchange(HttpRequest.PUT(
                        "/api/setlists/" + gig.id() + "/items/" + secondItemId, Map.of("move", "up"))
                .cookie(cookie), SetlistDetail.class).body();

        assertEquals(detail.items().get(1).title(), moved.items().get(0).title());
        assertEquals(firstTitle, moved.items().get(1).title());
        assertEquals(1, moved.items().get(0).position());

        client.exchange(HttpRequest.PUT("/api/setlists/" + gig.id() + "/items/" + secondItemId,
                Map.of("move", "down")).cookie(cookie), SetlistDetail.class);
    }

    @Test
    void deletingASongRemovesItFromEverySetlist() {
        Cookie cookie = login(DEMO_EMAIL, DEMO_PASSWORD);
        SongResponse song = client.exchange(HttpRequest.POST("/api/songs",
                        Map.of("title", "Short Lived " + System.nanoTime(), "originalKey", "C",
                                "sheetBody", "[C]one [F]two"))
                .cookie(cookie), SongResponse.class).body();

        SetlistSummary setlist = client.exchange(HttpRequest.POST("/api/setlists",
                        Map.of("name", "Cleanup gig " + System.nanoTime()))
                .cookie(cookie), SetlistSummary.class).body();
        client.exchange(HttpRequest.POST("/api/setlists/" + setlist.id() + "/items",
                Map.of("songId", song.id())).cookie(cookie), SetlistDetail.class);

        client.exchange(HttpRequest.DELETE("/api/songs/" + song.id()).cookie(cookie), Map.class);

        SetlistDetail after = client.retrieve(
                HttpRequest.GET("/api/setlists/" + setlist.id()).cookie(cookie), SetlistDetail.class);
        assertEquals(0, after.itemCount());
        assertTrue(after.items().isEmpty());
    }

    @Test
    void anotherMembersSetlistIsNotFound() {
        Cookie demo = login(DEMO_EMAIL, DEMO_PASSWORD);
        List<SetlistSummary> setlists = client.retrieve(HttpRequest.GET("/api/setlists").cookie(demo),
                Argument.listOf(SetlistSummary.class));
        String setlistId = setlists.get(0).id();

        Cookie other = registerMember("grace+" + System.nanoTime() + "@club.test", "Grace Other");
        HttpClientResponseException error = assertThrows(HttpClientResponseException.class,
                () -> client.retrieve(HttpRequest.GET("/api/setlists/" + setlistId).cookie(other), SetlistDetail.class));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatus());
    }
}
