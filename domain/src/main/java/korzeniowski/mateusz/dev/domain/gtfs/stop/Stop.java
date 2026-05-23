package korzeniowski.mateusz.dev.domain.gtfs.stop;

public record Stop(
        StopId id,
        String code,
        String name,
        double latitude,
        double longitude,
        WheelchairBoarding wheelchairBoarding
) {
}
