package korzeniowski.mateusz.dev.app.route.persistence;

import korzeniowski.mateusz.dev.app.route.RouteRepository;
import korzeniowski.mateusz.dev.app.route.domain.Route;
import korzeniowski.mateusz.dev.app.route.domain.RouteId;
import korzeniowski.mateusz.dev.app.route.domain.RouteType;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.util.List;

import static korzeniowski.mateusz.dev.gtfsdb.jooq.Tables.ROUTES;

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
                        RouteType.fromCode(record.get(ROUTES.ROUTE_TYPE))
                ));
    }
}
