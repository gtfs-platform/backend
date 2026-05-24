package korzeniowski.mateusz.dev.common.page;

import java.util.List;
import java.util.function.Function;

public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long total
) {
    public int totalPages() {
        return size == 0 ? 0 : (int) Math.ceil((double) total / size);
    }

    public <U> PageResponse<U> map(Function<T, U> mapper) {
        return new PageResponse<>(content.stream().map(mapper).toList(), page, size, total);
    }

}
