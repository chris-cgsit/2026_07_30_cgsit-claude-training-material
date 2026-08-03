package at.cgs.training.seminar.service;

/**
 * Raised when a customer does not exist <em>within the current tenant</em>.
 * A customer of another tenant is "not found", never "forbidden" — the API must
 * not reveal that the record exists elsewhere.
 */
public class KundeNotFoundException extends RuntimeException {

    private final Long kundeId;

    public KundeNotFoundException(Long kundeId) {
        super("Kunde " + kundeId + " existiert nicht.");
        this.kundeId = kundeId;
    }

    public Long kundeId() {
        return kundeId;
    }
}
