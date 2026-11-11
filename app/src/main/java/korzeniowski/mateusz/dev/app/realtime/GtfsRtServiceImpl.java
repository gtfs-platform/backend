package korzeniowski.mateusz.dev.app.realtime;

import com.github.benmanes.caffeine.cache.Cache;
import korzeniowski.mateusz.dev.app.feed.FileDownloader;
import korzeniowski.mateusz.dev.app.feed.RestClientProperties;
import korzeniowski.mateusz.dev.app.realtime.domain.TripDelay;
import korzeniowski.mateusz.dev.app.realtime.domain.TripId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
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
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var tripUpdates = executor.submit(() -> fileDownloader.download(feeds.tripUpdatesPath()));
            var vehiclePositions = executor.submit(() -> fileDownloader.download(feeds.vehiclePositionsPath()));
            var alerts = executor.submit(() -> fileDownloader.download(feeds.alertsPath()));

            var tripUpdatesFile = tripUpdates.get();
            vehiclePositions.get();
            alerts.get();

            Map<TripId, List<TripDelay>> byTrip = parser.parse(tripUpdatesFile.bytes()).stream()
                    .collect(Collectors.groupingBy(TripDelay::tripId));
            tripDelaysCache.invalidateAll();
            tripDelaysCache.putAll(byTrip);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("GTFS-RT refresh interrupted", exception);
        } catch (ExecutionException exception) {
            throw new RuntimeException("GTFS-RT feed download failed", exception.getCause());
        }
    }

}
