package at.cgs.training.seminar.service;

/**
 * Thrown when a seminar id does not exist.
 */
public class SeminarNotFoundException extends RuntimeException {

    private final Long seminarId;

    public SeminarNotFoundException(Long seminarId) {
        super("Seminar not found: " + seminarId);
        this.seminarId = seminarId;
    }

    public Long seminarId() {
        return seminarId;
    }
}
