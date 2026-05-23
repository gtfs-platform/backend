package korzeniowski.mateusz.dev.common;

public record SortSpec<F>(
        F sortBy,
        SortDirection sortDir
) {
    public SortSpec {
        if (sortDir == null) sortDir = SortDirection.ASC;
    }

}
