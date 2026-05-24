package korzeniowski.mateusz.dev.app.gtfs.departure;

import io.swagger.v3.oas.annotations.media.Schema;
import korzeniowski.mateusz.dev.service.gtfs.departure.DepartureFilter;

import java.time.LocalDate;

public record DepartureFilterPayload(
        @Schema(description = "Departure date, defaults to today") LocalDate date,
        @Schema(description = "Filter by route short name (exact match, e.g. \"55A\")") String shortName,
        @Schema(description = "Filter by route type: 0 = Tram, 3 = Bus") Integer routeType,
        @Schema(description = "Maximum number of departures to return") Integer limit
) {

    public DepartureFilter toFilter() {
        return new DepartureFilter(
                date != null ? date : LocalDate.now(),
                shortName,
                routeType,
                limit
        );
    }

}
