package korzeniowski.mateusz.dev.app.gtfsimport.entity;

public record RouteEntity(
        String routeId,
        String agencyId,
        String routeShortName,
        String routeLongName,
        String routeDesc,
        Short routeType,
        String routeUrl,
        String routeColor,
        String routeTextColor,
        Integer routeSortOrder,
        Short continuousPickup,
        Short continuousDropOff
) {
}
