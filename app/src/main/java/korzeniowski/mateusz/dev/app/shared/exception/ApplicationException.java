package korzeniowski.mateusz.dev.app.shared.exception;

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
