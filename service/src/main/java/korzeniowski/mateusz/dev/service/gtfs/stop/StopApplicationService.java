package korzeniowski.mateusz.dev.service.gtfs.stop;

import korzeniowski.mateusz.dev.common.PageResponse;
import korzeniowski.mateusz.dev.common.SortSpec;

public interface StopApplicationService {
    PageResponse<StopResponse> findAll(StopFilter filter, SortSpec<StopSortField> sort, int page, int size);

    StopDetailsResponse findById(String stopId);

}
