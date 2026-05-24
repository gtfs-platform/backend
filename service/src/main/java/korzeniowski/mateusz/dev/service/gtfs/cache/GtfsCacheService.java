package korzeniowski.mateusz.dev.service.gtfs.cache;

import com.github.benmanes.caffeine.cache.Cache;
import korzeniowski.mateusz.dev.domain.gtfs.departure.Departure;
import korzeniowski.mateusz.dev.domain.gtfs.route.Route;
import korzeniowski.mateusz.dev.domain.gtfs.route.RouteId;
import korzeniowski.mateusz.dev.domain.gtfs.stop.Stop;
import korzeniowski.mateusz.dev.domain.gtfs.stop.StopId;
import korzeniowski.mateusz.dev.infrastructure.config.cache.DepartureCacheKey;
import korzeniowski.mateusz.dev.infrastructure.gtfs.repository.RouteRepository;
import korzeniowski.mateusz.dev.infrastructure.gtfs.repository.StopRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GtfsCacheService {
    private final StopRepository stopRepository;
    private final RouteRepository routeRepository;

    private final Cache<StopId, Stop> stopCache;
    private final Cache<StopId, List<RouteId>> stopRouteIdsCache;
    private final Cache<RouteId, Route> routeCache;
    private final Cache<LocalDate, Set<String>> activeServicesCache;
    private final Cache<DepartureCacheKey, List<Departure>> departuresCache;

    public void warm() {
        StopWatch watch = new StopWatch("Cache warming");

        activeServicesCache.invalidateAll();
        departuresCache.invalidateAll();

        watch.start("routes");
        warmRoutes();
        watch.stop();

        watch.start("stops");
        warmStops();
        watch.stop();

        watch.start("stopRouteIds");
        warmStopRouteIds();
        watch.stop();

        log.debug(watch.prettyPrint(TimeUnit.SECONDS));
    }

    private void warmRoutes() {
        Map<RouteId, Route> routes = routeRepository.findAll().stream()
                .collect(Collectors.toMap(Route::id, Function.identity()));
        routeCache.invalidateAll();
        routeCache.putAll(routes);
    }

    private void warmStops() {
        Map<StopId, Stop> stops = stopRepository.findAll().stream()
                .collect(Collectors.toMap(Stop::id, Function.identity()));
        stopCache.invalidateAll();
        stopCache.putAll(stops);
    }

    private void warmStopRouteIds() {
        Map<StopId, List<RouteId>> stopRouteIds = stopRepository.findRouteIdsByStop();
        stopRouteIdsCache.invalidateAll();
        stopRouteIdsCache.putAll(stopRouteIds);
    }

}
