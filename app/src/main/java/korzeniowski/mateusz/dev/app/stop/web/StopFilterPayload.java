package korzeniowski.mateusz.dev.app.stop.web;

import io.swagger.v3.oas.annotations.media.Schema;
import korzeniowski.mateusz.dev.app.stop.StopFilter;

public record StopFilterPayload(
        @Schema(description = "Filter by stop name (partial, case-insensitive)")
        String name
) {
    public StopFilter toFilter() {
        return new StopFilter(name);
    }

}
