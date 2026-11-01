package korzeniowski.mateusz.dev.app.departure;

import korzeniowski.mateusz.dev.app.departure.domain.Departure;
import korzeniowski.mateusz.dev.app.stop.domain.StopId;

import java.util.List;
import java.util.Set;

public interface DepartureRepository {
    List<Departure> findByStopAndServices(StopId stopId, Set<String> serviceIds);

}
