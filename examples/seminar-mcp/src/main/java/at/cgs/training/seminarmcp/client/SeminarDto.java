package at.cgs.training.seminarmcp.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/** What seminar-api answers for a seminar. Unknown fields are ignored on purpose:
 *  the API may grow without breaking this server. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SeminarDto(Long id,
                         String title,
                         String description,
                         String startDate,
                         String endDate,
                         Integer durationInDays,
                         Integer maxParticipants,
                         Integer bookedSeats,
                         Integer freeSeats,
                         BigDecimal priceEuro) {
}
