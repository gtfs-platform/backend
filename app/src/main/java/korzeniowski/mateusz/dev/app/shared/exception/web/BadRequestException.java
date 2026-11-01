package korzeniowski.mateusz.dev.app.shared.exception.web;

import org.springframework.http.HttpStatus;

public abstract class BadRequestException extends ApiErrorException {
    protected BadRequestException(Object... detailMessageArguments) {
        super(HttpStatus.BAD_REQUEST, detailMessageArguments);
    }

}
