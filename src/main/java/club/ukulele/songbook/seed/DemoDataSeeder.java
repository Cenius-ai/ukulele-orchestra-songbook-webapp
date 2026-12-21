package club.ukulele.songbook.seed;

import io.micronaut.context.event.ApplicationEventListener;
import io.micronaut.runtime.event.ApplicationStartupEvent;
import jakarta.inject.Singleton;

/**
 * Seeds the demo songbook on the normal boot path, so a fresh clone (or a warm container that
 * skipped the installer) always opens onto a populated app.
 */
@Singleton
public class DemoDataSeeder implements ApplicationEventListener<ApplicationStartupEvent> {

    private final SeedService seedService;

    public DemoDataSeeder(SeedService seedService) {
        this.seedService = seedService;
    }

    @Override
    public void onApplicationEvent(ApplicationStartupEvent event) {
        seedService.seed();
    }
}
