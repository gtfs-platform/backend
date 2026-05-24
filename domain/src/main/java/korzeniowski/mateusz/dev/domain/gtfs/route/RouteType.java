package korzeniowski.mateusz.dev.domain.gtfs.route;

public enum RouteType {
    TRAM,
    BUS;

    public static RouteType fromCode(Short code) {
        if (code == null) {
            throw new InvalidRouteTypeException((short) -1);
        }
        return switch (code.intValue()) {
            case 0 -> TRAM;
            case 3 -> BUS;
            default -> throw new InvalidRouteTypeException(code);
        };
    }

}
