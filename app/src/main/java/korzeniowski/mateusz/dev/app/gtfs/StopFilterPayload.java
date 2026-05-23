package korzeniowski.mateusz.dev.app.gtfs;

import korzeniowski.mateusz.dev.service.gtfs.StopFilter;

public record StopFilterPayload(
        String name
) {
    public StopFilter toFilter() {
        return new StopFilter(name);
    }

}
