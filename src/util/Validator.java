package util;
 
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
 
/** Small input-checking helpers used by the menu layer. */
public final class Validator {
    private Validator() { }
 
    public static boolean isNotBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }
 
    /** Room numbers look like B-214 or A-5. */
    public static boolean isValidRoom(String room) {
        return room != null && room.matches("[A-Za-z]-\\d{1,4}");
    }
 
    public static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("Date must be in yyyy-MM-dd format");
        }
    }
 
    public static int parsePositiveInt(String text, String field) {
        try {
            int v = Integer.parseInt(text.trim());
            if (v <= 0) {
                throw new IllegalArgumentException(field + " must be greater than zero");
            }
            return v;
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(field + " must be a whole number");
        }
    }
}
