package korzeniowski.mateusz.dev.app.stop;

import korzeniowski.mateusz.dev.app.route.domain.RouteId;
import korzeniowski.mateusz.dev.app.stop.domain.Stop;
import korzeniowski.mateusz.dev.app.stop.domain.StopId;

import java.util.List;
import java.util.Map;

public interface StopRepository {
    List<Stop> findAll();

    Map<StopId, List<RouteId>> findRouteIdsByStop();

}
