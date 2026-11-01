package korzeniowski.mateusz.dev.app.departure.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record GtfsTime(int totalSeconds) implements Comparable<GtfsTime> {

    public static GtfsTime parse(String value) {
        String[] parts = value.split(":");
        int hours = Integer.parseInt(parts[0]);
        int minutes = Integer.parseInt(parts[1]);
        int seconds = Integer.parseInt(parts[2]);
        return new GtfsTime(hours * 3600 + minutes * 60 + seconds);
    }

    public boolean isNextDay() {
        return totalSeconds >= 86400;
    }

    public int hour() {
        return totalSeconds / 3600;
    }

    public int minute() {
        return (totalSeconds % 3600) / 60;
    }

    public LocalDateTime toLocalDateTime(LocalDate serviceDate) {
        return serviceDate
                .plusDays(totalSeconds / 86400)
                .atStartOfDay()
                .plusSeconds(totalSeconds % 86400);
    }

    @Override
    public int compareTo(GtfsTime other) {
        return Integer.compare(this.totalSeconds, other.totalSeconds);
    }

    @Override
    public String toString() {
        return "%02d:%02d:%02d".formatted(hour(), minute(), totalSeconds % 60);
    }

}
