package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.domain.gtfs.route.Route;

import java.util.List;

public interface RouteRepository {
    List<Route> findAll();

}
