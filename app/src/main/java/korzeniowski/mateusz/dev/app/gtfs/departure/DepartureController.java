package korzeniowski.mateusz.dev.app.gtfs.departure;

import io.swagger.v3.oas.annotations.Operation;
import korzeniowski.mateusz.dev.service.gtfs.departure.DepartureApplicationService;
import korzeniowski.mateusz.dev.service.gtfs.departure.DepartureResponse;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/stops/{stopId}/departures")
@RequiredArgsConstructor
public class DepartureController {
    private final DepartureApplicationService departureApplicationService;

    @Operation(
            summary = "Find all departures for stop",
            description = "Find all departures by stop and by given filter"
    )
    @GetMapping
    public List<DepartureResponse> findByStop(
            @PathVariable String stopId,
            @ParameterObject DepartureFilterPayload filter
    ) {
        return departureApplicationService.findByStop(stopId, filter.toFilter());
    }

}
