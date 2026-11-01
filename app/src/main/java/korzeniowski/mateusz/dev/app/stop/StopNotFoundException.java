package korzeniowski.mateusz.dev.app.stop;

import korzeniowski.mateusz.dev.app.shared.exception.web.NotFoundException;

public class StopNotFoundException extends NotFoundException {
    public StopNotFoundException(String id) {
        super(id);
    }

}
