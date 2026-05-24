package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.domain.gtfs.route.RouteId;
import korzeniowski.mateusz.dev.domain.gtfs.stop.Stop;
import korzeniowski.mateusz.dev.domain.gtfs.stop.StopId;

import java.util.List;
import java.util.Map;

public interface StopRepository {
    List<Stop> findAll();

    Map<StopId, List<RouteId>> findRouteIdsByStop();

}
