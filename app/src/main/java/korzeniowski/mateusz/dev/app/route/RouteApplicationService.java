package korzeniowski.mateusz.dev.app.route;

import java.util.List;

public interface RouteApplicationService {
    List<RouteResponse> findAll(RouteFilter filter);

}
