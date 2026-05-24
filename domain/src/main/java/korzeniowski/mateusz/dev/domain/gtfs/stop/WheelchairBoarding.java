package korzeniowski.mateusz.dev.domain.gtfs.stop;

public enum WheelchairBoarding {
    NO_INFO,
    ACCESSIBLE,
    NOT_ACCESSIBLE;

    public static WheelchairBoarding fromCode(Short code) {
        if (code == null) {
            throw new InvalidWheelchairBoardingException((short) -1);
        }
        return switch (code.intValue()) {
            case 0 -> NO_INFO;
            case 1 -> ACCESSIBLE;
            case 2 -> NOT_ACCESSIBLE;
            default -> throw new InvalidWheelchairBoardingException(code);
        };
    }

}
