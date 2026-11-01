package korzeniowski.mateusz.dev.app.shared.page;

import io.swagger.v3.oas.annotations.media.Schema;

public record PageRequest(
        @Schema(defaultValue = "0")
        Integer page,

        @Schema(defaultValue = "20", maximum = "100")
        Integer size
) {
    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    public PageRequest {
        if (page == null || page < 0) page = DEFAULT_PAGE;
        if (size == null || size < 1) size = DEFAULT_SIZE;
        if (size > MAX_SIZE) size = MAX_SIZE;
    }

}
