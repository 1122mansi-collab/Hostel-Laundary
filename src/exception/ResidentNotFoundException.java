package exception;
 
/** Thrown when a resident ID or room number does not exist. */
public class ResidentNotFoundException extends RuntimeException {
    public ResidentNotFoundException(String message) {
        super(message);
    }
}
