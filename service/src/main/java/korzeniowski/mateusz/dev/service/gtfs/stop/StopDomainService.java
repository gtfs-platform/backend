package korzeniowski.mateusz.dev.service.gtfs.stop;

import korzeniowski.mateusz.dev.common.page.PageResponse;
import korzeniowski.mateusz.dev.common.sort.SortDirection;
import korzeniowski.mateusz.dev.common.sort.SortSpec;
import korzeniowski.mateusz.dev.domain.gtfs.stop.Stop;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.text.Collator;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class StopDomainService {
    private final Collator collator;

    public PageResponse<Stop> find(Collection<Stop> stops, StopFilter filter, SortSpec<StopSortField> sort, int page, int size) {
        Stream<Stop> stream = stops.stream();
        if (!filter.isEmpty()) {
            stream = stream.filter(filter.toPredicate());
        }
        List<Stop> filtered = stream.sorted(comparatorFor(sort)).toList();

        long total = filtered.size();
        List<Stop> pageContent = filtered.stream()
                .skip((long) page * size)
                .limit(size)
                .toList();

        return new PageResponse<>(pageContent, page, size, total);
    }

    private Comparator<Stop> comparatorFor(SortSpec<StopSortField> sort) {
        StopSortField field = sort.sortBy() != null ? sort.sortBy() : StopSortField.NAME;
        Comparator<Stop> comparator = switch (field) {
            case NAME -> Comparator.comparing((Stop stop) -> Objects.requireNonNullElse(stop.name(), ""), collator);
            case CODE -> Comparator.comparing((Stop stop) -> Objects.requireNonNullElse(stop.code(), ""), collator);
        };
        return sort.sortDir() == SortDirection.DESC ? comparator.reversed() : comparator;
    }

}
