package korzeniowski.mateusz.dev.app.route;

import korzeniowski.mateusz.dev.app.route.domain.Route;
import korzeniowski.mateusz.dev.app.route.domain.RouteType;

import java.util.function.Predicate;

public record RouteFilter(
        String shortName,
        Integer type
) {
    public boolean isEmpty() {
        return shortName == null && type == null;
    }

    public Predicate<Route> toPredicate() {
        Predicate<Route> predicate = route -> true;
        if (shortName != null) {
            predicate = predicate.and(route -> route.shortName().toLowerCase().contains(shortName.toLowerCase()));
        }
        if (type != null) {
            predicate = predicate.and(route -> route.type() == RouteType.fromCode(type.shortValue()));
        }
        return predicate;
    }

}
