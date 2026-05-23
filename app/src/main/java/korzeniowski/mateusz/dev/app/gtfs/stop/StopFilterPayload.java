package korzeniowski.mateusz.dev.app.gtfs.stop;

import korzeniowski.mateusz.dev.service.gtfs.stop.StopFilter;

public record StopFilterPayload(
        String name
) {
    public StopFilter toFilter() {
        return new StopFilter(name);
    }

}
