package korzeniowski.mateusz.dev.service.scheduled;

import korzeniowski.mateusz.dev.service.gtfs.cache.GtfsCacheService;
import korzeniowski.mateusz.dev.service.gtfs.download.GtfsStaticImportService;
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
