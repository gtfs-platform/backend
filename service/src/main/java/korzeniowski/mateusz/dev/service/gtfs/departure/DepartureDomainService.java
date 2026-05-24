package korzeniowski.mateusz.dev.service.gtfs.departure;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Stream;

@Service
public class DepartureDomainService {

    public List<DepartureResponse> find(List<DepartureResponse> departures, DepartureFilter filter) {
        Stream<DepartureResponse> stream = departures.stream();
        if (!filter.isEmpty()) {
            stream = stream.filter(filter.toPredicate());
        }
        if (filter.limit() != null) {
            stream = stream.limit(filter.limit());
        }
        return stream.toList();
    }

}
