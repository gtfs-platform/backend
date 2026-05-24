package korzeniowski.mateusz.dev.app.exception;

import korzeniowski.mateusz.dev.common.exception.ApplicationException;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Locale;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler(ApplicationException.class)
    ProblemDetail handleDomainException(ApplicationException exception, Locale locale) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        String message = messageSource.getMessage(
                exception.messageCode(), exception.messageArguments(), exception.messageCode(), locale
        );
        problemDetail.setDetail(message);
        return problemDetail;
    }

}
