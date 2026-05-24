package korzeniowski.mateusz.dev.app.gtfs.stop;

import korzeniowski.mateusz.dev.common.page.PageRequest;
import korzeniowski.mateusz.dev.common.page.PageResponse;
import korzeniowski.mateusz.dev.service.gtfs.stop.StopApplicationService;
import korzeniowski.mateusz.dev.service.gtfs.stop.StopDetailsResponse;
import korzeniowski.mateusz.dev.service.gtfs.stop.StopResponse;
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

    @GetMapping
    public PageResponse<StopResponse> findAll(
            @ParameterObject StopFilterPayload filter,
            @ParameterObject StopSortSpec sort,
            @ParameterObject PageRequest pageRequest
    ) {
        return stopApplicationService.findAll(filter.toFilter(), sort.toSortSpec(), pageRequest.page(), pageRequest.size());
    }

    @GetMapping("/{id}")
    public StopDetailsResponse findById(@PathVariable String id) {
        return stopApplicationService.findById(id);
    }

}
