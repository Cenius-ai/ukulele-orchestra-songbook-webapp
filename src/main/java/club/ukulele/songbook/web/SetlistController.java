package club.ukulele.songbook.web;

import club.ukulele.songbook.dto.SetlistDtos.AddItemRequest;
import club.ukulele.songbook.dto.SetlistDtos.SetlistDetail;
import club.ukulele.songbook.dto.SetlistDtos.SetlistRequest;
import club.ukulele.songbook.dto.SetlistDtos.SetlistSummary;
import club.ukulele.songbook.dto.SetlistDtos.UpdateItemRequest;
import club.ukulele.songbook.service.AuthService;
import club.ukulele.songbook.service.SetlistService;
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

import java.util.List;
import java.util.Map;

/** Gig setlists and their items, scoped to the signed-in member. */
@Controller("/api/setlists")
@Produces(MediaType.APPLICATION_JSON)
public class SetlistController {

    private final SetlistService setlistService;
    private final AuthService auth;

    public SetlistController(SetlistService setlistService, AuthService auth) {
        this.setlistService = setlistService;
        this.auth = auth;
    }

    @Get
    public List<SetlistSummary> list(HttpRequest<?> request) {
        return setlistService.list(auth.requireMember(request).getId());
    }

    @Get("/{id}")
    public SetlistDetail get(@PathVariable String id, HttpRequest<?> request) {
        return setlistService.get(auth.requireMember(request).getId(), id);
    }

    @Post
    public SetlistSummary create(@Body SetlistRequest body, HttpRequest<?> request) {
        return setlistService.create(auth.requireMember(request).getId(), body);
    }

    @Put("/{id}")
    public SetlistSummary update(@PathVariable String id, @Body SetlistRequest body, HttpRequest<?> request) {
        return setlistService.update(auth.requireMember(request).getId(), id, body);
    }

    @Delete("/{id}")
    public Map<String, String> delete(@PathVariable String id, HttpRequest<?> request) {
        setlistService.delete(auth.requireMember(request).getId(), id);
        return Map.of("status", "deleted");
    }

    @Post("/{id}/items")
    public SetlistDetail addItem(@PathVariable String id, @Body AddItemRequest body, HttpRequest<?> request) {
        return setlistService.addItem(auth.requireMember(request).getId(), id, body);
    }

    @Put("/{id}/items/{itemId}")
    public SetlistDetail updateItem(@PathVariable String id, @PathVariable String itemId,
                                    @Body UpdateItemRequest body, HttpRequest<?> request) {
        return setlistService.updateItem(auth.requireMember(request).getId(), id, itemId, body);
    }

    @Delete("/{id}/items/{itemId}")
    public SetlistDetail deleteItem(@PathVariable String id, @PathVariable String itemId, HttpRequest<?> request) {
        return setlistService.deleteItem(auth.requireMember(request).getId(), id, itemId);
    }
}
