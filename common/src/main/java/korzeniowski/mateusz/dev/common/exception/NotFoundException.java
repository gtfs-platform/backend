package korzeniowski.mateusz.dev.common.exception;

import org.springframework.http.HttpStatus;

public abstract class NotFoundException extends ApiErrorException {
    protected NotFoundException(Object... detailMessageArguments) {
        super(HttpStatus.NOT_FOUND, detailMessageArguments);
    }

}
