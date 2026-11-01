package korzeniowski.mateusz.dev.app.departure;

import java.util.List;

public interface DepartureApplicationService {
    List<DepartureResponse> findByStop(String stopId, DepartureFilter filter);

}
