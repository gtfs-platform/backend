package korzeniowski.mateusz.dev.domain.gtfs.route;

public enum RouteType {
    TRAM,
    BUS;

    public static RouteType fromGtfs(Short code) {
        if (code == null) {
            throw new IllegalArgumentException("Route type is required");
        }
        return switch (code.intValue()) {
            case 0 -> TRAM;
            case 3 -> BUS;
            default -> throw new IllegalArgumentException("Unknown route type: " + code);
        };
    }

}
