package kg.helicopterflight.model;

public enum BookingStatus {
    PAID, COMPLETED, CANCELLED;

    /** A paid booking can be completed or cancelled. Nothing else can change. */
    public boolean canMoveTo(BookingStatus next) {
        return this == PAID && (next == COMPLETED || next == CANCELLED);
    }

    /** Active bookings take seats or block the helicopter. */
    public boolean isActive() {
        return this == PAID;
    }
}
