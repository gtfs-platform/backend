package korzeniowski.mateusz.dev.service.gtfs.stop;

import korzeniowski.mateusz.dev.common.page.PageResponse;
import korzeniowski.mateusz.dev.common.sort.SortSpec;

public interface StopApplicationService {
    PageResponse<StopResponse> findAll(StopFilter filter, SortSpec<StopSortField> sort, int page, int size);

    StopDetailsResponse findById(String stopId);

}
