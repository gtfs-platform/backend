package korzeniowski.mateusz.dev.app.route;

import korzeniowski.mateusz.dev.app.route.domain.Route;

import java.util.List;

public interface RouteRepository {
    List<Route> findAll();

}
