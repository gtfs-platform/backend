package korzeniowski.mateusz.dev.app.shared.page;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.function.Function;

public record PageResponse<T>(
        @Schema(description = "Page items")
        List<T> content,

        @Schema(description = "Zero-based page index")
        int page,

        @Schema(description = "Number of items per page")
        int size,

        @Schema(description = "Total number of matching items")
        long total
) {
    public int totalPages() {
        return size == 0 ? 0 : (int) Math.ceil((double) total / size);
    }

    public <U> PageResponse<U> map(Function<T, U> mapper) {
        return new PageResponse<>(content.stream().map(mapper).toList(), page, size, total);
    }

}
