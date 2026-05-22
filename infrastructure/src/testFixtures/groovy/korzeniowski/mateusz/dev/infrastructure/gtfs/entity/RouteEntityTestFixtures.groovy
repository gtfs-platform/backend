package korzeniowski.mateusz.dev.infrastructure.gtfs.entity

class RouteEntityTestFixtures {

    static final RouteEntity ROUTE_1 = new RouteEntity(
        "R1", "MPK", "1", "Helenówek - Chocianowice",
        null, 0 as short, null, "FF0000", "FFFFFF",
        null, null, null
    )

    static final RouteEntity ROUTE_2 = new RouteEntity(
        "R2", "MPK", "50", "Retkinia - Olechów",
        null, 3 as short, null, "0000FF", "FFFFFF",
        null, null, null
    )

}
