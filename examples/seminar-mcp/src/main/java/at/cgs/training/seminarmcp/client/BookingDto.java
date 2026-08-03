package at.cgs.training.seminarmcp.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BookingDto(Long id,
                         Long seminarId,
                         String seminarTitle,
                         String participantName,
                         String participantEmail,
                         String bookedAt,
                         String status,
                         Long kundeId) {
}
