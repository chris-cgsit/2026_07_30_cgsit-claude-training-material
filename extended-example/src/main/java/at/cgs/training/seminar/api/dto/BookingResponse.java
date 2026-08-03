package at.cgs.training.seminar.api.dto;

import at.cgs.training.seminar.domain.BookingStatus;

import java.time.LocalDateTime;

/**
 * Booking as returned by the API, including the title of the booked seminar.
 */
public record BookingResponse(
        Long id,
        Long seminarId,
        String seminarTitle,
        String participantName,
        String participantEmail,
        LocalDateTime bookedAt,
        BookingStatus status,
        Long kundeId) {
}
