package korzeniowski.mateusz.dev.domain.gtfs.route;

public record Route(
        RouteId id,
        String shortName,
        RouteType type
) {
}
