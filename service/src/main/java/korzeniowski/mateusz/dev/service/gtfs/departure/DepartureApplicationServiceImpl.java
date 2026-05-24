package korzeniowski.mateusz.dev.service.gtfs.departure;

import com.github.benmanes.caffeine.cache.Cache;
import korzeniowski.mateusz.dev.domain.gtfs.departure.Departure;
import korzeniowski.mateusz.dev.infrastructure.config.cache.DepartureCacheKey;
import korzeniowski.mateusz.dev.domain.gtfs.route.Route;
import korzeniowski.mateusz.dev.domain.gtfs.route.RouteId;
import korzeniowski.mateusz.dev.domain.gtfs.stop.StopId;
import korzeniowski.mateusz.dev.infrastructure.gtfs.repository.DepartureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DepartureApplicationServiceImpl implements DepartureApplicationService {
    private final DepartureRepository departureRepository;
    private final ActiveServiceResolver activeServiceResolver;
    private final Cache<DepartureCacheKey, List<Departure>> departuresCache;
    private final Cache<RouteId, Route> routeCache;

    @Override
    public List<DepartureResponse> findByStop(String stopId, LocalDate date) {
        var id = new StopId(stopId);
        var key = new DepartureCacheKey(id, date);

        List<Departure> departures = departuresCache.get(key, k -> {
            Set<String> activeServices = activeServiceResolver.resolve(date);
            return departureRepository.findByStopAndServices(id, activeServices);
        });

        return departures.stream()
                .map(departure -> DepartureResponse.from(departure, routeCache.getIfPresent(departure.routeId())))
                .toList();
    }

}
