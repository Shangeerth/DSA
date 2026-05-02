package xyz.hnd.dsa.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateTimeParser {

    private static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Parse a string in "yyyy-MM-dd HH:mm:ss" to LocalDateTime, or null if invalid
    public static LocalDateTime parseDateTime(String value) {
        try {
            return LocalDateTime.parse(value, DATE_TIME);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date/time format. Expected: yyyy-MM-dd HH:mm:ss");
            return null;
        }
    }

    public static String format(LocalDateTime dt) {
        return dt.format(DATE_TIME);
    }
}
