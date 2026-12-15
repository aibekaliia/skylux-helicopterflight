package kg.helicopterflight.exception;

/** Base class of all our own exceptions. */
public class AppException extends RuntimeException {

    public AppException(String message) {
        super(message);
    }
}
