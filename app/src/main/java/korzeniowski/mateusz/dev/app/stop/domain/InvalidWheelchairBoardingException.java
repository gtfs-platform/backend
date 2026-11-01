package korzeniowski.mateusz.dev.app.stop.domain;

import korzeniowski.mateusz.dev.app.shared.exception.EnumMappingException;

public class InvalidWheelchairBoardingException extends EnumMappingException {
    public InvalidWheelchairBoardingException(short code) {
        super(code);
    }
}
