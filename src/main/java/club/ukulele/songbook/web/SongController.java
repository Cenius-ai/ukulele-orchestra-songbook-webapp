package club.ukulele.songbook.web;

import club.ukulele.songbook.dto.SongDtos.SongRequest;
import club.ukulele.songbook.dto.SongDtos.SongResponse;
import club.ukulele.songbook.dto.SongDtos.SongSummary;
import club.ukulele.songbook.service.AuthService;
import club.ukulele.songbook.service.SongService;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Delete;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.PathVariable;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.annotation.Produces;
import io.micronaut.http.annotation.Put;
import io.micronaut.http.annotation.QueryValue;

import java.util.List;
import java.util.Map;

/** Song sheet CRUD, scoped to the signed-in member. */
@Controller("/api/songs")
@Produces(MediaType.APPLICATION_JSON)
public class SongController {

    private final SongService songService;
    private final AuthService auth;

    public SongController(SongService songService, AuthService auth) {
        this.songService = songService;
        this.auth = auth;
    }

    @Get
    public List<SongSummary> list(@Nullable @QueryValue("q") String query, HttpRequest<?> request) {
        return songService.list(auth.requireMember(request).getId(), query);
    }

    @Get("/{id}")
    public SongResponse get(@PathVariable String id, HttpRequest<?> request) {
        return songService.get(auth.requireMember(request).getId(), id);
    }

    @Post
    public SongResponse create(@Body SongRequest body, HttpRequest<?> request) {
        return songService.create(auth.requireMember(request).getId(), body);
    }

    @Put("/{id}")
    public SongResponse update(@PathVariable String id, @Body SongRequest body, HttpRequest<?> request) {
        return songService.update(auth.requireMember(request).getId(), id, body);
    }

    @Delete("/{id}")
    public Map<String, String> delete(@PathVariable String id, HttpRequest<?> request) {
        songService.delete(auth.requireMember(request).getId(), id);
        return Map.of("status", "deleted");
    }
}
