package korzeniowski.mateusz.dev.infrastructure.gtfs.entity;

public record RouteEntity(
        String routeId,
        String agencyId,
        String routeShortName,
        String routeLongName,
        String routeDesc,
        Integer routeType,
        String routeUrl,
        String routeColor,
        String routeTextColor,
        Integer routeSortOrder,
        Integer continuousPickup,
        Integer continuousDropOff
) {
}
