package korzeniowski.mateusz.dev.domain.gtfs.stop;

public enum WheelchairBoarding {
    NO_INFO,
    ACCESSIBLE,
    NOT_ACCESSIBLE;

    public static WheelchairBoarding fromGtfs(Short code) {
        if (code == null) {
            throw new IllegalArgumentException("Wheelchair boarding is required");
        }
        return switch (code.intValue()) {
            case 0 -> NO_INFO;
            case 1 -> ACCESSIBLE;
            case 2 -> NOT_ACCESSIBLE;
            default -> throw new IllegalArgumentException("Unknown wheelchair boarding: " + code);
        };
    }

}
