package exception;
 
/** Thrown when an order is moved to a stage that is not the next one in the lifecycle. */
public class InvalidStatusTransitionException extends RuntimeException {
    public InvalidStatusTransitionException(String message) {
        super(message);
    }
}
