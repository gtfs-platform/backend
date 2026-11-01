package korzeniowski.mateusz.dev.app.gtfsimport;

import korzeniowski.mateusz.dev.app.cache.GtfsCacheService;
import korzeniowski.mateusz.dev.app.gtfsimport.GtfsStaticImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GtfsImportScheduler {
    private final GtfsStaticImportService gtfsStaticImportService;
    private final GtfsCacheService gtfsCacheService;

    @Scheduled(cron = "${gtfs.import.cron}")
    public void importStaticFeed() {
        if (gtfsStaticImportService.importStaticFeed()) {
            gtfsCacheService.warm();
        }
    }
}
