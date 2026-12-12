package resqhub.controllers;

import java.math.BigDecimal;

/** Helpers for printing values inside the JSP pages. */
public class Html {

    /** Escapes a value so that text typed by users can't add HTML to a page; null becomes "". */
    public static String esc(Object value) {
        if (value == null) {
            return "";
        }
        return value.toString()
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }

    /** Prints a quantity without extra zeros: 100.0 becomes "100" and 10.50 becomes "10.5". */
    public static String number(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }
}
