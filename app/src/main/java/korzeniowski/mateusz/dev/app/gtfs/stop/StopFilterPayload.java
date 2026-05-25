package korzeniowski.mateusz.dev.app.gtfs.stop;

import io.swagger.v3.oas.annotations.media.Schema;
import korzeniowski.mateusz.dev.service.gtfs.stop.StopFilter;

public record StopFilterPayload(
        @Schema(description = "Filter by stop name (partial, case-insensitive)")
        String name
) {
    public StopFilter toFilter() {
        return new StopFilter(name);
    }

}
