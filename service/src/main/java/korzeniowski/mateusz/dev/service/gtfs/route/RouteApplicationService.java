package korzeniowski.mateusz.dev.service.gtfs.route;

import java.util.List;

public interface RouteApplicationService {
    List<RouteResponse> findAll(RouteFilter filter);

}
