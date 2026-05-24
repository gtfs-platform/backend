package korzeniowski.mateusz.dev.service.gtfs.departure;

import java.util.List;

public interface DepartureApplicationService {
    List<DepartureResponse> findByStop(String stopId, DepartureFilter filter);

}
