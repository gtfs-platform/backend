package korzeniowski.mateusz.dev.app.route.domain;

import korzeniowski.mateusz.dev.app.shared.exception.EnumMappingException;

public class InvalidRouteTypeException extends EnumMappingException {
    public InvalidRouteTypeException(short code) {
        super(code);
    }

}
