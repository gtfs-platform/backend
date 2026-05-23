package korzeniowski.mateusz.dev.service.gtfs.stop;

import korzeniowski.mateusz.dev.domain.gtfs.stop.Stop;

import java.util.function.Predicate;

public record StopFilter(
        String nameQuery
) {
    public boolean isEmpty() {
        return nameQuery == null;
    }

    public Predicate<Stop> toPredicate() {
        return stop -> stop.name() != null && stop.name().toLowerCase().contains(nameQuery.toLowerCase());
    }

}
