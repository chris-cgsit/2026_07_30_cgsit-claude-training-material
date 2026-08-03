package at.cgs.training.seminar.api.dto;

import java.time.LocalDateTime;

/**
 * Customer as returned by the API. The tenant is deliberately not part of the
 * payload: a client never chooses it, the header does.
 */
public record KundeResponse(
        Long id,
        String name,
        String email,
        String firma,
        LocalDateTime createdAt,
        long bookingCount) {
}
