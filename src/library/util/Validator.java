package library.util;

import java.util.regex.Pattern;

// validates inputs or records 

public class Validator {

    private static final Pattern ISBN_PATTERN =
        Pattern.compile("^(\\d{9}[\\dXx]|\\d{13}|[\\d\\-]{10,17})$");
    
    // Restricts to alphanumerics/underscore
    public static String validateUsername(String username) {
        if (username == null || username.trim().isEmpty())
            return "Username cannot be empty.";
        if (username.trim().length() < 3)
            return "Username must be at least 3 characters.";
        if (username.trim().length() > 50)
            return "Username cannot exceed 50 characters.";
        if (!username.matches("[a-zA-Z0-9_]+"))
            return "Username may only contain letters, digits, and underscores.";
        return "";
    }
    
    // validate password
    public static String validatePassword(String password) {
        if (password == null || password.isEmpty())
            return "Password cannot be empty.";
        if (password.length() < 6)
            return "Password must be at least 6 characters.";
        return "";
    }
    
    // validate book title
    public static String validateTitle(String title) {
        if (title == null || title.trim().isEmpty())
            return "Title cannot be empty.";
        if (title.trim().length() > 255)
            return "Title cannot exceed 255 characters.";
        return "";
    }
    
    // validate name of author
    public static String validateAuthor(String author) {
        if (author == null || author.trim().isEmpty())
            return "Author cannot be empty.";
        if (author.trim().length() > 150)
            return "Author name cannot exceed 150 characters.";
        return "";
    }

    
    // validate ISBN input
    public static String validateISBN(String isbn) {
        if (isbn == null || isbn.trim().isEmpty())
            return "ISBN cannot be empty.";
        String stripped = isbn.trim().replaceAll("[\\s-]", "");
        if (!ISBN_PATTERN.matcher(stripped).matches())
            return "ISBN format is invalid. Use ISBN-10 or ISBN-13.";
        return "";
    }
    
    // validate year input
    public static String validateYear(String yearStr) {
        if (yearStr == null || yearStr.trim().isEmpty())
            return "Year cannot be empty.";
        try {
            int year = Integer.parseInt(yearStr.trim());
            int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
            if (year < 1000 || year > currentYear)
                return "Year must be between 1000 and " + currentYear + ".";
        } catch (NumberFormatException e) {
            return "Year must be a valid number.";
        }
        return "";
    }
    
    // validate range of copies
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
