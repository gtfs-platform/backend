package korzeniowski.mateusz.dev.app.stop.web;

import korzeniowski.mateusz.dev.app.shared.sort.SortDirection;
import korzeniowski.mateusz.dev.app.shared.sort.SortSpec;
import korzeniowski.mateusz.dev.app.stop.StopSortField;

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
