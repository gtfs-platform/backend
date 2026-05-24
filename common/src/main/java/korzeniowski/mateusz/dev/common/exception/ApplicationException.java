package korzeniowski.mateusz.dev.common.exception;

public abstract class ApplicationException extends RuntimeException {
    private final Object[] messageArguments;

    protected ApplicationException(Object... messageArguments) {
        this.messageArguments = messageArguments;
    }

    public String messageCode() {
        return "exception." + getClass().getSimpleName();
    }

    public Object[] messageArguments() {
        return messageArguments;
    }

}
