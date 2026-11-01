package korzeniowski.mateusz.dev.app.stop.web;

import io.swagger.v3.oas.annotations.Operation;
import korzeniowski.mateusz.dev.app.shared.page.PageRequest;
import korzeniowski.mateusz.dev.app.shared.page.PageResponse;
import korzeniowski.mateusz.dev.app.stop.StopApplicationService;
import korzeniowski.mateusz.dev.app.stop.StopDetailsResponse;
import korzeniowski.mateusz.dev.app.stop.StopResponse;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/stops")
@RequiredArgsConstructor
public class StopController {
    private final StopApplicationService stopApplicationService;

    @Operation(
            summary = "Find all stops",
            description = "Find paged list of stops by given filter"
    )
    @GetMapping
    public PageResponse<StopResponse> findAll(
            @ParameterObject StopFilterPayload filter,
            @ParameterObject StopSortSpec sort,
            @ParameterObject PageRequest pageRequest
    ) {
        return stopApplicationService.findAll(filter.toFilter(), sort.toSortSpec(), pageRequest.page(), pageRequest.size());
    }

    @Operation(
            summary = "Find stop by id",
            description = "Find stop and its routes, by given id"
    )
    @GetMapping("/{id}")
    public StopDetailsResponse findById(@PathVariable String id) {
        return stopApplicationService.findById(id);
    }

}
