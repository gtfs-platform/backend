package korzeniowski.mateusz.dev.app.gtfs.route;

import io.swagger.v3.oas.annotations.Operation;
import korzeniowski.mateusz.dev.service.gtfs.route.RouteApplicationService;
import korzeniowski.mateusz.dev.service.gtfs.route.RouteResponse;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/routes")
@RequiredArgsConstructor
public class RouteController {
    private final RouteApplicationService routeApplicationService;

    @Operation(
            summary = "Find all routes",
            description = "Find all routes matching given filter"
    )
    @GetMapping
    public List<RouteResponse> findAll(
            @ParameterObject RouteFilterPayload payload
    ) {
        return routeApplicationService.findAll(payload.toFilter());
    }

}
