package korzeniowski.mateusz.dev.common.sort;

public record SortSpec<F>(
        F sortBy,
        SortDirection sortDir
) {
    public SortSpec {
        if (sortDir == null) sortDir = SortDirection.ASC;
    }

}
