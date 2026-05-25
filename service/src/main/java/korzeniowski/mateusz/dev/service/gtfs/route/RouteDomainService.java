package korzeniowski.mateusz.dev.service.gtfs.route;

import korzeniowski.mateusz.dev.common.sort.NaturalSort;
import korzeniowski.mateusz.dev.domain.gtfs.route.Route;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Service
public class RouteDomainService {
    private static final Comparator<Route> ROUTE_ORDER = Comparator
            .comparing(Route::type)
            .thenComparing(Route::shortName, NaturalSort.comparator());

    public List<Route> find(Collection<Route> routes, RouteFilter filter) {
        Stream<Route> stream = routes.stream();
        if (!filter.isEmpty()) {
            stream = stream.filter(filter.toPredicate());
        }
        return stream.sorted(ROUTE_ORDER).toList();
    }

}
