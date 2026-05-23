package korzeniowski.mateusz.dev.domain.gtfs.stop;

public enum WheelchairBoarding {
    NO_INFO,
    ACCESSIBLE,
    NOT_ACCESSIBLE;

    public static WheelchairBoarding fromGtfs(int code) {
        return switch (code) {
            case 1 -> ACCESSIBLE;
            case 2 -> NOT_ACCESSIBLE;
            default -> NO_INFO;
        };
    }

}
