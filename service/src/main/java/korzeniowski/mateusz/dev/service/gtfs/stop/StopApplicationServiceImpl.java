package korzeniowski.mateusz.dev.service.gtfs.stop;

import com.github.benmanes.caffeine.cache.Cache;
import korzeniowski.mateusz.dev.common.PageResponse;
import korzeniowski.mateusz.dev.common.SortSpec;
import korzeniowski.mateusz.dev.domain.gtfs.stop.Stop;
import korzeniowski.mateusz.dev.domain.gtfs.stop.StopId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StopApplicationServiceImpl implements StopApplicationService {
    private final Cache<StopId, Stop> stopCache;
    private final StopDomainService stopDomainService;

    @Override
    public PageResponse<StopResponse> findAll(StopFilter filter, SortSpec<StopSortField> sort, int page, int size) {
        return stopDomainService
                .find(stopCache.asMap().values(), filter, sort, page, size)
                .map(StopResponse::from);
    }

}
