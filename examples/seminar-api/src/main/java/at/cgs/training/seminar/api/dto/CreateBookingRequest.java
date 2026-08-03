package at.cgs.training.seminar.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Payload for booking a seat in a seminar.
 */
public record CreateBookingRequest(

        @NotNull
        Long seminarId,

        @NotBlank
        @Size(max = 150)
        String participantName,

        @NotBlank
        @Email
        @Size(max = 200)
        String participantEmail) {
}
