package korzeniowski.mateusz.dev.app.shared.sort;

public record SortSpec<F>(
        F sortBy,
        SortDirection sortDir
) {
    public SortSpec {
        if (sortDir == null) sortDir = SortDirection.ASC;
    }

}
