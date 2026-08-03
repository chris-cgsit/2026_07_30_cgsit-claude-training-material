package at.cgs.training.seminar.domain;

/**
 * Lifecycle of a single booking.
 */
public enum BookingStatus {

    /** Seat is reserved but not yet paid for. */
    RESERVED,

    /** Booking is confirmed and billed. */
    CONFIRMED,

    /** Booking was withdrawn by the participant or the office. */
    CANCELLED;

    /**
     * Whether a booking in this status still takes up a seat of the seminar.
     */
    public boolean occupiesSeat() {
        return switch (this) {
            case RESERVED, CONFIRMED -> true;
            case CANCELLED -> false;
        };
    }
}
