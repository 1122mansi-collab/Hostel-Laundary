package exception;
 
/** Thrown when an order request breaks a business rule (bad quantity, past date, unknown order). */
public class InvalidOrderException extends RuntimeException {
    public InvalidOrderException(String message) {
        super(message);
    }
}
