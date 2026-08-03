package at.cgs.seminar;

import java.util.ArrayList;
import java.util.List;

/**
 * Fachlogik rund um Buchungen.
 */
public class BookingService {

    private final List<Booking> bookings = new ArrayList<>();

    public Booking create(Booking booking) {
        validate(booking);
        // Absichtlich falsch: Log ueber System.out statt ueber einen Logger.
        System.out.println("Buchung angelegt fuer " + booking.getParticipantEmail());
        bookings.add(booking);
        return booking;
    }

    public List<Booking> findAll() {
        return List.copyOf(bookings);
    }

    private void validate(Booking booking) {
        if (booking.getParticipantEmail() == null || booking.getParticipantEmail().isBlank()) {
            throw new IllegalArgumentException("participantEmail is required");
        }
        if (booking.getSeminarId() == null) {
            throw new IllegalArgumentException("seminarId is required");
        }
        if (booking.getPrice() < 0) {
            throw new IllegalArgumentException("price must not be negative");
        }
    }
}
