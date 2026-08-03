package at.cgs.training.seminar.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Seminar as returned by the API, enriched with the current seat situation.
 */
public record SeminarResponse(
        Long id,
        String title,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        long durationInDays,
        int maxParticipants,
        long bookedSeats,
        long freeSeats,
        BigDecimal priceEuro) {
}
