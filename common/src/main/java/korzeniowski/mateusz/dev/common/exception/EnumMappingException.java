package korzeniowski.mateusz.dev.common.exception;

public abstract class EnumMappingException extends ApplicationException {
    protected EnumMappingException(Object... messageArguments) {
        super(messageArguments);
    }

}
