package korzeniowski.mateusz.dev.app.shared.sort;

import java.util.Comparator;
import java.util.Objects;

public final class NaturalSort {
    private NaturalSort() {}

    public static Comparator<String> comparator() {
        return (a, b) -> compare(
                Objects.requireNonNullElse(a, ""),
                Objects.requireNonNullElse(b, "")
        );
    }

    private static int compare(String a, String b) {
        int i = 0, j = 0;
        while (i < a.length() && j < b.length()) {
            boolean aDigit = Character.isDigit(a.charAt(i));
            boolean bDigit = Character.isDigit(b.charAt(j));

            if (aDigit && bDigit) {
                int startI = i, startJ = j;
                while (i < a.length() && Character.isDigit(a.charAt(i))) i++;
                while (j < b.length() && Character.isDigit(b.charAt(j))) j++;
                int result = Integer.compare(
                        Integer.parseInt(a.substring(startI, i)),
                        Integer.parseInt(b.substring(startJ, j))
                );
                if (result != 0) return result;
            } else {
                int result = Character.compare(
                        Character.toLowerCase(a.charAt(i)),
                        Character.toLowerCase(b.charAt(j))
                );
                if (result != 0) return result;
                i++;
                j++;
            }
        }
        return Integer.compare(a.length() - i, b.length() - j);
    }

}
