package utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Input validation helpers for login, booking, and PNR search forms.
 */
public class Validation {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    public static boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * Validates passenger age (must be an integer between 1 and 120).
     *
     * @return error message if invalid, or null if valid
     */
    public static String validateAge(String ageText) {
        if (isNullOrEmpty(ageText)) {
            return "Please enter passenger age.";
        }
        try {
            int age = Integer.parseInt(ageText.trim());
            if (age < 1 || age > 120) {
                return "Passenger age must be between 1 and 120.";
            }
            return null;
        } catch (NumberFormatException e) {
            return "Passenger age must be a valid whole number.";
        }
    }

    /**
     * Validates journey date in YYYY-MM-DD format and ensures it is not in the past.
     *
     * @return error message if invalid, or null if valid
     */
    public static String validateJourneyDate(String dateText) {
        if (isNullOrEmpty(dateText)) {
            return "Please enter a journey date (YYYY-MM-DD).";
        }
        try {
            LocalDate date = LocalDate.parse(dateText.trim(), DATE_FORMATTER);
            if (date.isBefore(LocalDate.now())) {
                return "Journey date cannot be in the past.";
            }
            return null;
        } catch (DateTimeParseException e) {
            return "Invalid date format. Please use YYYY-MM-DD (e.g., " + LocalDate.now().plusDays(1) + ").";
        }
    }

    /**
     * Validates passenger name (at least 2 characters, letters/spaces/dots/hyphens).
     */
    public static String validatePassengerName(String name) {
        if (isNullOrEmpty(name)) {
            return "Please enter passenger name.";
        }
        String trimmed = name.trim();
        if (trimmed.length() < 2) {
            return "Passenger name must be at least 2 characters.";
        }
        if (!trimmed.matches("[a-zA-Z .'-]+")) {
            return "Passenger name may only contain letters and spaces.";
        }
        return null;
    }
}
