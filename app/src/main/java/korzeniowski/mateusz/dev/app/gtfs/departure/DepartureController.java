package korzeniowski.mateusz.dev.app.gtfs.departure;

import korzeniowski.mateusz.dev.service.gtfs.departure.DepartureApplicationService;
import korzeniowski.mateusz.dev.service.gtfs.departure.DepartureResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/stops/{stopId}/departures")
@RequiredArgsConstructor
public class DepartureController {
    private final DepartureApplicationService departureApplicationService;

    @GetMapping
    public List<DepartureResponse> findByStop(
            @PathVariable String stopId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return departureApplicationService.findByStop(stopId, date != null ? date : LocalDate.now());
    }

}
