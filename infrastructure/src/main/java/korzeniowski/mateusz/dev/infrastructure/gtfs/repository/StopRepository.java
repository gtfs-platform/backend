package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.domain.gtfs.stop.Stop;

import java.util.List;

public interface StopRepository {
    List<Stop> findAll();

}
