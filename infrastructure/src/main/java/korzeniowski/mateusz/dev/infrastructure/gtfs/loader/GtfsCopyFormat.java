package korzeniowski.mateusz.dev.infrastructure.gtfs.loader;

import java.time.Duration;
import java.time.LocalDate;

final class GtfsCopyFormat {
    private GtfsCopyFormat() {}

    static String text(String value) {
        if (value == null) return "\\N";
        return value.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "\\r");
    }

    static String number(Number value) {
        return value == null ? "\\N" : value.toString();
    }

    static String bool(Boolean value) {
        return value == null ? "\\N" : (value ? "t" : "f");
    }

    static String date(LocalDate value) {
        return value == null ? "\\N" : value.toString();
    }

    static String interval(Duration value) {
        if (value == null) return "\\N";
        long total = value.getSeconds();
        return String.format("%02d:%02d:%02d", total / 3600, (total % 3600) / 60, total % 60);
    }

}
