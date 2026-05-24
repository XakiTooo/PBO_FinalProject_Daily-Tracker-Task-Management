package app.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

// Utility class untuk format dan parsing tanggal.
public class DateUtil {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter DISPLAY_DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    
    // Untuk fitur simulasi ganti hari
    private static LocalDate simulatedDate = null;
    
    // Mengambil tanggal hari ini (atau tanggal simulasi jika sedang aktif).
    public static LocalDate getToday() {
        return simulatedDate != null ? simulatedDate : LocalDate.now();
    }
    
    // Tambahkan hari ke tanggal simulasi.
    public static void addSimulatedDays(int days) {
        if (simulatedDate == null) {
            simulatedDate = LocalDate.now().plusDays(days);
        } else {
            simulatedDate = simulatedDate.plusDays(days);
        }
    }

    // Format LocalDate ke string "dd/MM/yyyy".
    public static String formatDate(LocalDate date) {
        if (date == null) return "";
        return date.format(DATE_FORMAT);
    }

    // Format LocalDate ke string tampilan "dd MMM yyyy".
    public static String formatDisplayDate(LocalDate date) {
        if (date == null) return "";
        return date.format(DISPLAY_DATE_FORMAT);
    }

    // Format LocalDateTime ke string "dd/MM/yyyy HH:mm:ss".
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.format(DATETIME_FORMAT);
    }

    // Parse string "dd/MM/yyyy" ke LocalDate.
    public static LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(dateStr.trim(), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    // Parse string "dd/MM/yyyy HH:mm:ss" ke LocalDateTime.
    public static LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) return null;
        try {
            return LocalDateTime.parse(dateTimeStr.trim(), DATETIME_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
