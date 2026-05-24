package korzeniowski.mateusz.dev.app.gtfs.departure;

import io.swagger.v3.oas.annotations.media.Schema;
import korzeniowski.mateusz.dev.service.gtfs.departure.DepartureFilter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

public record DepartureFilterPayload(
        @Schema(description = "Departure date (yyyy-MM-dd), defaults to current service date", type = "string", format = "date", example = "2025-05-24") LocalDate date,
        @Schema(description = "Filter by route short name (exact match, e.g. \"55A\")") String shortName,
        @Schema(description = "Filter by route type: 0 = Tram, 3 = Bus") Integer routeType
) {

    private static final ZoneId ZONE = ZoneId.of("Europe/Warsaw");
    private static final LocalTime SERVICE_DAY_CUTOFF = LocalTime.of(4, 0);

    public DepartureFilter toFilter() {
        return new DepartureFilter(
                date != null ? date : serviceDate(),
                shortName,
                routeType
        );
    }

    private static LocalDate serviceDate() {
        return LocalTime.now(ZONE).isBefore(SERVICE_DAY_CUTOFF)
                ? LocalDate.now(ZONE).minusDays(1)
                : LocalDate.now(ZONE);
    }

}
