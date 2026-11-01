package korzeniowski.mateusz.dev.app.stop;

import korzeniowski.mateusz.dev.app.stop.domain.Stop;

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
