package at.cgs.training.seminar.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Payload for creating a customer.
 */
public record CreateKundeRequest(

        @NotBlank
        @Size(max = 150)
        String name,

        @NotBlank
        @Email
        @Size(max = 200)
        String email,

        @Size(max = 150)
        String firma) {
}
