package korzeniowski.mateusz.dev.service.gtfs.departure;

import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class DepartureDomainService {

    public List<DepartureResponse> find(List<DepartureResponse> departures, DepartureFilter filter) {
        var stream = filter.isEmpty()
                ? departures.stream()
                : departures.stream().filter(filter.toPredicate());
        return stream.sorted(Comparator.comparing(DepartureResponse::departureTime)).toList();
    }

}
