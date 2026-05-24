package korzeniowski.mateusz.dev.service.gtfs.departure;

import com.github.benmanes.caffeine.cache.Cache;
import korzeniowski.mateusz.dev.domain.gtfs.calendar.CalendarException;
import korzeniowski.mateusz.dev.domain.gtfs.calendar.ExceptionType;
import korzeniowski.mateusz.dev.domain.gtfs.calendar.ServiceCalendar;
import korzeniowski.mateusz.dev.infrastructure.gtfs.repository.CalendarRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ActiveServiceResolver {
    private final CalendarRepository calendarRepository;
    private final Cache<LocalDate, Set<String>> activeServicesCache;

    public Set<String> resolve(LocalDate date) {
        return activeServicesCache.get(date, this::compute);
    }

    private Set<String> compute(LocalDate date) {
        Set<String> active = calendarRepository.findCoveringDate(date).stream()
                .filter(calendar -> calendar.operatesOn(date.getDayOfWeek()))
                .map(ServiceCalendar::serviceId)
                .collect(HashSet::new, HashSet::add, HashSet::addAll);

        for (CalendarException exception : calendarRepository.findExceptionsForDate(date)) {
            if (exception.type() == ExceptionType.ADDED) {
                active.add(exception.serviceId());
            } else {
                active.remove(exception.serviceId());
            }
        }

        return Collections.unmodifiableSet(active);
    }

}
