package korzeniowski.mateusz.dev.service.gtfs.realtime;

import com.github.benmanes.caffeine.cache.Cache;
import korzeniowski.mateusz.dev.domain.gtfs.trip.TripDelay;
import korzeniowski.mateusz.dev.domain.gtfs.trip.TripId;
import korzeniowski.mateusz.dev.external.file.FileDownloader;
import korzeniowski.mateusz.dev.external.web.config.RestClientProperties;
import korzeniowski.mateusz.dev.service.gtfs.parser.GtfsRtParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.StructuredTaskScope;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GtfsRtServiceImpl implements GtfsRtService {
    private final FileDownloader fileDownloader;
    private final RestClientProperties properties;
    private final GtfsRtParser parser;
    private final Cache<TripId, List<TripDelay>> tripDelaysCache;

    @Override
    public void refresh() {
        var feeds = properties.feeds();
        try (var scope = StructuredTaskScope.open()) {
            var tripUpdates = scope.fork(() -> fileDownloader.download(feeds.tripUpdatesPath()));
            scope.fork(() -> fileDownloader.download(feeds.vehiclePositionsPath()));
            scope.fork(() -> fileDownloader.download(feeds.alertsPath()));

            scope.join();

            Map<TripId, List<TripDelay>> byTrip = parser.parse(tripUpdates.get().bytes()).stream()
                    .collect(Collectors.groupingBy(TripDelay::tripId));
            tripDelaysCache.invalidateAll();
            tripDelaysCache.putAll(byTrip);
        } catch (InterruptedException exception) {
            throw new RuntimeException("GTFS-RT refresh interrupted", exception);
        }
    }

}
