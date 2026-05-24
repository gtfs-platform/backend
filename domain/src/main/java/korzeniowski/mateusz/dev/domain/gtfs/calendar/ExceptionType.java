package korzeniowski.mateusz.dev.domain.gtfs.calendar;

public enum ExceptionType {
    ADDED,
    REMOVED;

    public static ExceptionType fromCode(short code) {
        return switch (code) {
            case 1 -> ADDED;
            case 2 -> REMOVED;
            default -> throw new InvalidExceptionTypeException(code);
        };
    }

}
