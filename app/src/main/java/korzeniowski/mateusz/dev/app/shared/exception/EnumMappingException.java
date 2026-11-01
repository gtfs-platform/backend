package korzeniowski.mateusz.dev.app.shared.exception;

public abstract class EnumMappingException extends ApplicationException {
    protected EnumMappingException(Object... messageArguments) {
        super(messageArguments);
    }

}
