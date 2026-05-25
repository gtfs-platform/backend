package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.domain.gtfs.departure.Departure;
import korzeniowski.mateusz.dev.domain.gtfs.stop.StopId;

import java.util.List;
import java.util.Set;

public interface DepartureRepository {
    List<Departure> findByStopAndServices(StopId stopId, Set<String> serviceIds);

}
