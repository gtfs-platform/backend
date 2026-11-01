package korzeniowski.mateusz.dev.app.stop.domain;

public record Stop(
        StopId id,
        String code,
        String name,
        double latitude,
        double longitude,
        WheelchairBoarding wheelchairBoarding
) {
}
