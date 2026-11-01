package korzeniowski.mateusz.dev.app.route;

import com.github.benmanes.caffeine.cache.Cache;
import korzeniowski.mateusz.dev.app.route.domain.Route;
import korzeniowski.mateusz.dev.app.route.domain.RouteId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RouteApplicationServiceImpl implements RouteApplicationService {
    private final RouteDomainService routeDomainService;
    private final Cache<RouteId, Route> routeCache;

    @Override
    public List<RouteResponse> findAll(RouteFilter filter) {
        return routeDomainService
                .find(routeCache.asMap().values(), filter)
                .stream()
                .map(RouteResponse::from)
                .toList();
    }
}
