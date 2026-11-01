package korzeniowski.mateusz.dev.app.stop;

import io.swagger.v3.oas.annotations.media.Schema;
import korzeniowski.mateusz.dev.app.stop.domain.Stop;

public record StopResponse(
        @Schema(description = "GTFS stop ID")
        String id,

        @Schema(description = "Short stop code displayed at the stop")
        String code,

        @Schema(description = "Full stop name")
        String name
) {
    public static StopResponse from(Stop stop) {
        return new StopResponse(
                stop.id().value(),
                stop.code(),
                stop.name()
        );
    }

}
