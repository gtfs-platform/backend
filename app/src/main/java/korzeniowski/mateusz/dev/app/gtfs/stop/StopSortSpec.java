package korzeniowski.mateusz.dev.app.gtfs.stop;

import korzeniowski.mateusz.dev.common.sort.SortDirection;
import korzeniowski.mateusz.dev.common.sort.SortSpec;
import korzeniowski.mateusz.dev.service.gtfs.stop.StopSortField;

public record StopSortSpec(
        StopSortField sortBy,
        SortDirection sortDir
) {
    public StopSortSpec {
        if (sortBy == null) sortBy = StopSortField.NAME;
        if (sortDir == null) sortDir = SortDirection.ASC;
    }

    public SortSpec<StopSortField> toSortSpec() {
        return new SortSpec<>(sortBy, sortDir);
    }

}
