package at.cgs.training.seminarmcp.client;

public record CreateBookingDto(Long seminarId, String participantName, String participantEmail) {
}
