package korzeniowski.mateusz.dev.service.gtfs.cache;

import com.github.benmanes.caffeine.cache.Cache;
import korzeniowski.mateusz.dev.domain.gtfs.route.Route;
import korzeniowski.mateusz.dev.domain.gtfs.route.RouteId;
import korzeniowski.mateusz.dev.domain.gtfs.stop.Stop;
import korzeniowski.mateusz.dev.domain.gtfs.stop.StopId;
import korzeniowski.mateusz.dev.infrastructure.gtfs.repository.RouteRepository;
import korzeniowski.mateusz.dev.infrastructure.gtfs.repository.StopRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class CacheWarmingService {
    private final StopRepository stopRepository;
    private final RouteRepository routeRepository;

    private final Cache<StopId, Stop> stopCache;
    private final Cache<StopId, List<RouteId>> stopRouteIdsCache;
    private final Cache<RouteId, Route> routeCache;

    public void warm() {
        StopWatch watch = new StopWatch("Cache warming");
        watch.start("stops");
        warmStops();
        watch.stop();

        watch.start("stopRouteIds");
        warmStopRouteIds();
        watch.stop();

        watch.start("routes");
        warmRoutes();
        watch.stop();

        log.debug(watch.prettyPrint(TimeUnit.SECONDS));
    }

    private void warmStops() {
        stopCache.invalidateAll();
        stopRepository.findAll().forEach(stop -> stopCache.put(stop.id(), stop));
    }

    private void warmStopRouteIds() {
        stopRouteIdsCache.invalidateAll();
        stopRepository.findRouteIdsByStop().forEach(stopRouteIdsCache::put);
    }

    private void warmRoutes() {
        routeCache.invalidateAll();
        routeRepository.findAll().forEach(route -> routeCache.put(route.id(), route));
    }

}
