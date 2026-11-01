package korzeniowski.mateusz.dev.app.departure.domain;

import korzeniowski.mateusz.dev.app.shared.exception.EnumMappingException;

public class InvalidExceptionTypeException extends EnumMappingException {
    public InvalidExceptionTypeException(short code) {
        super(code);
    }

}
