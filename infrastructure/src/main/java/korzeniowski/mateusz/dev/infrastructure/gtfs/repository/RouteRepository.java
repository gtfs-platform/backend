package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.RouteEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.tables.records.RoutesRecord;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.Tables.ROUTES;

@Repository
@RequiredArgsConstructor
public class RouteRepository {
    private static final int BATCH_SIZE = 500;

    private final DSLContext dsl;

    public void saveAll(List<RouteEntity> routes) {
        for (int offset = 0; offset < routes.size(); offset += BATCH_SIZE) {
            var chunk = routes.subList(offset, Math.min(offset + BATCH_SIZE, routes.size()));
            dsl.batch(chunk.stream().map(this::upsertQuery).toList()).execute();
        }
    }

    private Query upsertQuery(RouteEntity route) {
        var record = toRecord(route);
        return dsl.insertInto(ROUTES)
                .set(record)
                .onConflict(ROUTES.ROUTE_ID)
                .doUpdate()
                .set(record);
    }

    private RoutesRecord toRecord(RouteEntity route) {
        var record = new RoutesRecord();
        record.setRouteId(route.routeId());
        record.setAgencyId(route.agencyId());
        record.setRouteShortName(route.routeShortName());
        record.setRouteLongName(route.routeLongName());
        record.setRouteDesc(route.routeDesc());
        record.setRouteType(route.routeType());
        record.setRouteUrl(route.routeUrl());
        record.setRouteColor(route.routeColor());
        record.setRouteTextColor(route.routeTextColor());
        record.setRouteSortOrder(route.routeSortOrder());
        record.setContinuousPickup(route.continuousPickup());
        record.setContinuousDropOff(route.continuousDropOff());
        return record;
    }
}
