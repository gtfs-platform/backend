package korzeniowski.mateusz.dev.app.stop;

import com.github.benmanes.caffeine.cache.Cache;
import korzeniowski.mateusz.dev.app.shared.page.PageResponse;
import korzeniowski.mateusz.dev.app.shared.sort.SortSpec;
import korzeniowski.mateusz.dev.app.route.domain.RouteId;
import korzeniowski.mateusz.dev.app.stop.domain.Stop;
import korzeniowski.mateusz.dev.app.stop.domain.StopId;
import korzeniowski.mateusz.dev.app.stop.StopNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StopApplicationServiceImpl implements StopApplicationService {
    private final Cache<StopId, Stop> stopCache;
    private final Cache<StopId, List<RouteId>> stopRouteIdsCache;
    private final StopDomainService stopDomainService;

    @Override
    public PageResponse<StopResponse> findAll(StopFilter filter, SortSpec<StopSortField> sort, int page, int size) {
        return stopDomainService
                .find(stopCache.asMap().values(), filter, sort, page, size)
                .map(StopResponse::from);
    }

    @Override
    public StopDetailsResponse findById(String stopId) {
        var id = new StopId(stopId);
        Stop stop = Optional.ofNullable(stopCache.getIfPresent(id))
                .orElseThrow(() -> new StopNotFoundException(id.value()));
        List<String> routeIds = Optional.ofNullable(stopRouteIdsCache.getIfPresent(id))
                .orElse(List.of())
                .stream()
                .map(RouteId::value)
                .toList();
        return StopDetailsResponse.from(stop, routeIds);
    }

}
