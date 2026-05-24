package korzeniowski.mateusz.dev.service.gtfs.stop;

import korzeniowski.mateusz.dev.domain.gtfs.stop.Stop;

import java.util.function.Predicate;

public record StopFilter(
        String name
) {
    public boolean isEmpty() {
        return name == null;
    }

    public Predicate<Stop> toPredicate() {
        return stop -> stop.name() != null && stop.name().toLowerCase().contains(name.toLowerCase());
    }

}
