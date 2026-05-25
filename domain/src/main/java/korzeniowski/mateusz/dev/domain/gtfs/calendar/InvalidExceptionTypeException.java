package korzeniowski.mateusz.dev.domain.gtfs.calendar;

import korzeniowski.mateusz.dev.common.exception.EnumMappingException;

public class InvalidExceptionTypeException extends EnumMappingException {
    public InvalidExceptionTypeException(short code) {
        super(code);
    }

}
