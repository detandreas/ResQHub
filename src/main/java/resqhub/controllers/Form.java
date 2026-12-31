package resqhub.controllers;

import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;

/** Helpers for reading and checking the values that users send. */
public class Form {

    // local part: letters, digits and . _ % + -
    // domain: letters, digits, dots and hyphens, ending in a TLD of 2+ letters
    private static final Pattern EMAIL =
        Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /** Returns the value as a positive whole number, or null if it is missing or invalid. */
    public static Integer positiveInt(String value) {
        try {
            int number = Integer.parseInt(value);
            return number > 0 ? number : null;
        } catch (NumberFormatException e) { // also thrown when the value is missing
            return null;
        }
    }

    public static boolean isEmail(String value) {
        return value != null && EMAIL.matcher(value).matches();
    }

    /** Returns the trimmed field. Throws an exception if it is empty or too long. */
    public static String required(HttpServletRequest request, String name, String label, int maxLength) {
        String value = text(request, name, label, maxLength);
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Complete the " + label + " field.");
        }
        return value;
    }

    /** Returns the trimmed field, or "" if it is missing. Throws an exception if it is too long. */
    public static String text(HttpServletRequest request, String name, String label, int maxLength) {
        String value = request.getParameter(name);
        if (value == null) {
            return "";
        }
        // Browsers send a new line as two characters but count it as one for maxlength
        value = value.replace("\r\n", "\n").trim();
        if (value.length() > maxLength) {
            throw new IllegalArgumentException("The " + label + " field must be at most " + maxLength + " characters.");
        }
        return value;
    }
}
