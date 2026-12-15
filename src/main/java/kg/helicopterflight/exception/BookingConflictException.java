package kg.helicopterflight.exception;

/** Not enough seats, helicopter is busy, or the action is not allowed now. */
public class BookingConflictException extends AppException {

    public BookingConflictException(String message) {
        super(message);
    }
}
