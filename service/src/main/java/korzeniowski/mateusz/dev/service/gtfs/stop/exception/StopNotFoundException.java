package korzeniowski.mateusz.dev.service.gtfs.stop.exception;

import korzeniowski.mateusz.dev.common.exception.NotFoundException;

public class StopNotFoundException extends NotFoundException {
    public StopNotFoundException(String id) {
        super(id);
    }

}
