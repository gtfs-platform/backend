package korzeniowski.mateusz.dev.domain.gtfs.stop;

import korzeniowski.mateusz.dev.common.exception.EnumMappingException;

public class InvalidWheelchairBoardingException extends EnumMappingException {
    public InvalidWheelchairBoardingException(short code) {
        super(code);
    }
}
