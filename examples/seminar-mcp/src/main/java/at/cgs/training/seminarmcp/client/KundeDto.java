package at.cgs.training.seminarmcp.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record KundeDto(Long id,
                       String name,
                       String email,
                       String firma,
                       String createdAt,
                       Long bookingCount) {
}
