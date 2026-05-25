package korzeniowski.mateusz.dev.service.gtfs.departure;

import com.github.benmanes.caffeine.cache.Cache;
import korzeniowski.mateusz.dev.domain.gtfs.departure.Departure;
import korzeniowski.mateusz.dev.domain.gtfs.route.Route;
import korzeniowski.mateusz.dev.domain.gtfs.route.RouteId;
import korzeniowski.mateusz.dev.domain.gtfs.stop.StopId;
import korzeniowski.mateusz.dev.infrastructure.config.cache.DepartureCacheKey;
import korzeniowski.mateusz.dev.infrastructure.gtfs.repository.DepartureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DepartureApplicationServiceImpl implements DepartureApplicationService {
    private final DepartureRepository departureRepository;
    private final ActiveServiceResolver activeServiceResolver;
    private final DepartureDomainService departureDomainService;
    private final Cache<DepartureCacheKey, List<Departure>> departuresCache;
    private final Cache<RouteId, Route> routeCache;

    @Override
    public List<DepartureResponse> findByStop(String stopId, DepartureFilter filter) {
        var id = new StopId(stopId);
        var key = new DepartureCacheKey(id, filter.date());

        List<DepartureResponse> departures = departuresCache
                .get(key, k -> {
                    Set<String> activeServices = activeServiceResolver.resolve(filter.date());
                    return departureRepository.findByStopAndServices(id, activeServices);
                })
                .stream()
                .map(departure -> DepartureResponse.from(departure, routeCache.getIfPresent(departure.routeId())))
                .toList();

        return departureDomainService.find(departures, filter);
    }

}
