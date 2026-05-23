package korzeniowski.mateusz.dev.service.gtfs.cache;

import com.github.benmanes.caffeine.cache.Cache;
import korzeniowski.mateusz.dev.domain.gtfs.route.RouteId;
import korzeniowski.mateusz.dev.domain.gtfs.stop.Stop;
import korzeniowski.mateusz.dev.domain.gtfs.stop.StopId;
import korzeniowski.mateusz.dev.infrastructure.gtfs.repository.StopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class StopCacheWarmer implements ApplicationRunner {
    private final StopRepository stopRepository;
    private final Cache<StopId, Stop> stopCache;
    private final Cache<StopId, List<RouteId>> stopRouteIdsCache;

    @Override
    public void run(ApplicationArguments args) {
        warm();
    }

    public void warm() {
        stopCache.invalidateAll();
        stopRepository.findAll().forEach(stop -> stopCache.put(stop.id(), stop));
        stopRouteIdsCache.invalidateAll();
        stopRepository.findRouteIdsByStop().forEach(stopRouteIdsCache::put);
    }

}
