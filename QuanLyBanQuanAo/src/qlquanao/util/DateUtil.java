package qlquanao.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateUtil {
    public static final DateTimeFormatter DB_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DB_DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter DISPLAY_DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter DISPLAY_DATETIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    public static final DateTimeFormatter FILE_TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public static String nowDateTimeString() {
        return LocalDateTime.now().format(DB_DATETIME_FORMAT);
    }

    public static String nowDateString() {
        return LocalDate.now().format(DB_DATE_FORMAT);
    }

    public static String formatDisplayDate(String dbDate) {
        if (dbDate == null || dbDate.trim().isEmpty()) return "";
        try {
            LocalDate date = LocalDate.parse(dbDate.trim(), DB_DATE_FORMAT);
            return date.format(DISPLAY_DATE_FORMAT);
        } catch (DateTimeParseException e) {
            return dbDate;
        }
    }

    public static String formatDisplayDateTime(String dbDateTime) {
        if (dbDateTime == null || dbDateTime.trim().isEmpty()) return "";
        try {
            LocalDateTime dt = LocalDateTime.parse(dbDateTime.trim(), DB_DATETIME_FORMAT);
            return dt.format(DISPLAY_DATETIME_FORMAT);
        } catch (DateTimeParseException e) {
            return dbDateTime;
        }
    }

    public static LocalDate parseDate(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(text.trim(), DB_DATE_FORMAT);
        } catch (Exception e1) {
            try {
                return LocalDate.parse(text.trim(), DISPLAY_DATE_FORMAT);
            } catch (Exception e2) {
                return null;
            }
        }
    }

    public static String toDbDate(LocalDate date) {
        if (date == null) return null;
        return date.format(DB_DATE_FORMAT);
    }

    public static String toDisplayDate(LocalDate date) {
        if (date == null) return "";
        return date.format(DISPLAY_DATE_FORMAT);
    }
}
