package korzeniowski.mateusz.dev.app.stop;

import korzeniowski.mateusz.dev.app.shared.page.PageResponse;
import korzeniowski.mateusz.dev.app.shared.sort.SortSpec;

public interface StopApplicationService {
    PageResponse<StopResponse> findAll(StopFilter filter, SortSpec<StopSortField> sort, int page, int size);

    StopDetailsResponse findById(String stopId);

}
