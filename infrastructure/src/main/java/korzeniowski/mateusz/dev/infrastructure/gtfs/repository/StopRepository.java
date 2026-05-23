package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.domain.gtfs.Stop;

import java.util.List;

public interface StopRepository {
    List<Stop> findAll();

}
