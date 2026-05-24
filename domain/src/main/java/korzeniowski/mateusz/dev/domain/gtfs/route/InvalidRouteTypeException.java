package korzeniowski.mateusz.dev.domain.gtfs.route;

import korzeniowski.mateusz.dev.common.exception.EnumMappingException;

public class InvalidRouteTypeException extends EnumMappingException {
    public InvalidRouteTypeException(short code) {
        super(code);
    }

}
