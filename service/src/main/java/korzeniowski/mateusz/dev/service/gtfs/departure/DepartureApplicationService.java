package korzeniowski.mateusz.dev.service.gtfs.departure;

import java.time.LocalDate;
import java.util.List;

public interface DepartureApplicationService {
    List<DepartureResponse> findByStop(String stopId, LocalDate date);

}
