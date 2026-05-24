package korzeniowski.mateusz.dev.service.gtfs.departure;

import korzeniowski.mateusz.dev.domain.gtfs.route.RouteType;

import java.time.LocalDate;
import java.util.function.Predicate;

public record DepartureFilter(
        LocalDate date,
        String shortName,
        Integer routeType,
        Integer limit
) {

    public boolean isEmpty() {
        return shortName == null && routeType == null;
    }

    public Predicate<DepartureResponse> toPredicate() {
        Predicate<DepartureResponse> predicate = response -> true;
        if (shortName != null) {
            predicate = predicate.and(response ->
                    response.routeShortName() != null &&
                    response.routeShortName().equalsIgnoreCase(shortName)
            );
        }
        if (routeType != null) {
            String typeName = RouteType.fromCode(routeType.shortValue()).name();
            predicate = predicate.and(response -> typeName.equals(response.routeType()));
        }
        return predicate;
    }

}
