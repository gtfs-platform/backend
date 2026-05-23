package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.domain.gtfs.route.Route;
import korzeniowski.mateusz.dev.domain.gtfs.route.RouteId;
import korzeniowski.mateusz.dev.domain.gtfs.route.RouteType;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.util.List;

import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.Tables.ROUTES;

@Repository
@RequiredArgsConstructor
public class JooqRouteRepository implements RouteRepository {
    private final DSLContext dsl;

    @Override
    public List<Route> findAll() {
        return dsl.
                select(ROUTES.ROUTE_ID, ROUTES.ROUTE_SHORT_NAME, ROUTES.ROUTE_TYPE)
                .from(ROUTES)
                .fetch(record -> new Route(
                        new RouteId(record.get(ROUTES.ROUTE_ID)),
                        record.get(ROUTES.ROUTE_SHORT_NAME),
                        RouteType.fromGtfs(record.get(ROUTES.ROUTE_TYPE))
                ));
    }
}
