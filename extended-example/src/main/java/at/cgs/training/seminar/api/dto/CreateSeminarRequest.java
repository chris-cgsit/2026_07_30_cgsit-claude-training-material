package at.cgs.training.seminar.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Payload for creating a new seminar.
 */
public record CreateSeminarRequest(

        @NotBlank
        @Size(max = 200)
        String title,

        @Size(max = 2000)
        String description,

        @NotNull
        LocalDate startDate,

        @NotNull
        LocalDate endDate,

        @Min(1)
        int maxParticipants,

        @NotNull
        @Positive
        BigDecimal priceEuro) {
}
