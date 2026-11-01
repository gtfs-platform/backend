package korzeniowski.mateusz.dev.app.route.domain;

public record Route(
        RouteId id,
        String shortName,
        RouteType type
) {
}
