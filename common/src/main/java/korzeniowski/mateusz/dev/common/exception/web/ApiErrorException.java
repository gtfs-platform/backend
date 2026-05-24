package korzeniowski.mateusz.dev.common.exception.web;

import org.springframework.http.HttpStatusCode;
import org.springframework.web.ErrorResponseException;

public abstract class ApiErrorException extends ErrorResponseException {
    private final Object[] detailMessageArguments;

    protected ApiErrorException(HttpStatusCode status, Object... detailMessageArguments) {
        super(status);
        this.detailMessageArguments = detailMessageArguments;
    }

    @Override
    public String getDetailMessageCode() {
        return "problem.details." + getClass().getSimpleName();
    }

    @Override
    public Object[] getDetailMessageArguments() {
        return detailMessageArguments;
    }

}
