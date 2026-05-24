package korzeniowski.mateusz.dev.service.gtfs.route;

import korzeniowski.mateusz.dev.domain.gtfs.route.Route;
import korzeniowski.mateusz.dev.domain.gtfs.route.RouteType;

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
            predicate = predicate.and(route -> route.type() == RouteType.fromGtfs(type.shortValue()));
        }
        return predicate;
    }

}
