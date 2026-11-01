package korzeniowski.mateusz.dev.app.gtfsimport.parser;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

final class GtfsValueParser {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;

    private GtfsValueParser() {}

    static Duration parseTime(String value) {
        var parts = value.split(":");
        long totalSeconds = Long.parseLong(parts[0]) * 3600 + Long.parseLong(parts[1]) * 60 + Long.parseLong(parts[2]);
        return Duration.ofSeconds(totalSeconds);
    }

    static LocalDate parseDate(String value) {
        var normalized = nullIfBlank(value);
        return normalized != null ? LocalDate.parse(normalized, DATE_FORMAT) : null;
    }

    static boolean parseBool(String value) {
        return "1".equals(value);
    }

    static Short parseShort(String value) {
        return parseOrNull(value, Short::parseShort);
    }

    static Integer parseInteger(String value) {
        return parseOrNull(value, Integer::parseInt);
    }

    static Double parseDouble(String value) {
        return parseOrNull(value, Double::parseDouble);
    }

    static String nullIfBlank(String value) {
        return value != null && !value.isBlank() ? value : null;
    }

    private static <T> T parseOrNull(String value, Function<String, T> parser) {
        var normalized = nullIfBlank(value);
        return normalized != null ? parser.apply(normalized) : null;
    }

}
