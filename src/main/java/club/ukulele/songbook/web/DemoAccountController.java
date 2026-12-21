package club.ukulele.songbook.web;

import club.ukulele.songbook.dto.AuthDtos.DemoAccountResponse;
import club.ukulele.songbook.config.DemoAccount;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Produces;

/**
 * Publishes the demo credentials the startup seeder uses. The sign-in card renders exactly this
 * response, so the credential a visitor copies is always the credential that works.
 */
@Controller("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
public class DemoAccountController {

    @Get("/demo-account")
    public DemoAccountResponse demoAccount() {
        return new DemoAccountResponse(DemoAccount.EMAIL, DemoAccount.PASSWORD, DemoAccount.DISPLAY_NAME,
                DemoAccount.STANDARD_EMAIL, DemoAccount.STANDARD_PASSWORD);
    }
}
