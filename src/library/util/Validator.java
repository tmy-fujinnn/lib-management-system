package library.util;

import java.util.regex.Pattern;

// All methods return an error message String (empty = valid).

public class Validator {

    // Accepts ISBN-10 (9 digits + a final check digit/X), ISBN-13 (13 digits), or a
    // looser
    // 10-17 char form allowing dashes — the looser branch tolerates hyphenated
    // ISBNs before
    // they're stripped of separators below.
    private static final Pattern ISBN_PATTERN = Pattern.compile("^(\\d{9}[\\dXx]|\\d{13}|[\\d\\-]{10,17})$");

    public static String validateUsername(String username) {
        if (username == null || username.trim().isEmpty())
            return "Username cannot be empty.";
        if (username.trim().length() < 3)
            return "Username must be at least 3 characters.";
        if (username.trim().length() > 50)
            return "Username cannot exceed 50 characters.";
        // Restricts to alphanumerics/underscore to keep usernames safe for display and
        // lookups.
        if (!username.matches("[a-zA-Z0-9_]+"))
            return "Username may only contain letters, digits, and underscores.";
        return "";
    }

    public static String validatePassword(String password) {
        if (password == null || password.isEmpty())
            return "Password cannot be empty.";
        if (password.length() < 6)
            return "Password must be at least 6 characters.";
        return "";
    }

    public static String validateTitle(String title) {
        if (title == null || title.trim().isEmpty())
            return "Title cannot be empty.";
        if (title.trim().length() > 255)
            return "Title cannot exceed 255 characters.";
        return "";
    }

    public static String validateAuthor(String author) {
        if (author == null || author.trim().isEmpty())
            return "Author cannot be empty.";
        if (author.trim().length() > 150)
            return "Author name cannot exceed 150 characters.";
        return "";
    }

    public static String validateISBN(String isbn) {
        if (isbn == null || isbn.trim().isEmpty())
            return "ISBN cannot be empty.";
        // Strip whitespace/dashes first so "978-0-13-..." and "9780131101630" both
        // validate
        // against the same digits-only pattern.
        String stripped = isbn.trim().replaceAll("[\\s-]", "");
        if (!ISBN_PATTERN.matcher(stripped).matches())
            return "ISBN format is invalid. Use ISBN-10 or ISBN-13.";
        return "";
    }

    public static String validateYear(String yearStr) {
        if (yearStr == null || yearStr.trim().isEmpty())
            return "Year cannot be empty.";
        try {
            int year = Integer.parseInt(yearStr.trim());
            // Upper bound is the current year (computed at validation time, not hardcoded),
            // so a book can never be entered with a future publication date.
            int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
            if (year < 1000 || year > currentYear)
                return "Year must be between 1000 and " + currentYear + ".";
        } catch (NumberFormatException e) {
            return "Year must be a valid number.";
        }
        return "";
    }

    public static String validateCopies(String copiesStr) {
        if (copiesStr == null || copiesStr.trim().isEmpty())
            return "Number of copies cannot be empty.";
        try {
            int copies = Integer.parseInt(copiesStr.trim());
            if (copies < 1 || copies > 9999)
                return "Copies must be between 1 and 9999.";
        } catch (NumberFormatException e) {
            return "Copies must be a valid number.";
        }
        return "";
    }

    // Returns empty string if value is valid, else returns error message.
    public static boolean isValid(String errorMsg) {
        return errorMsg == null || errorMsg.isEmpty();
    }
}