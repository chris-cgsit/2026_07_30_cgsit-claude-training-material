package at.cgs.training.seminar.domain;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * A seat booked by one participant for one seminar.
 */
@Entity
@Table(name = "booking")
public class Booking extends PanacheEntity {

    @NotBlank
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    public String mandant;

    @NotNull
    @Column(name = "seminar_id", nullable = false)
    public Long seminarId;

    /**
     * The customer this booking belongs to. Name and e-mail below stay on the booking
     * as a snapshot taken at booking time — a later rename of the customer must not
     * silently rewrite historic bookings.
     */
    @Column(name = "kunde_id")
    public Long kundeId;

    @NotBlank
    @Size(max = 150)
    @Column(name = "participant_name", nullable = false, length = 150)
    public String participantName;

    @NotBlank
    @Size(max = 200)
    @Column(name = "participant_email", nullable = false, length = 200)
    public String participantEmail;

    @NotNull
    @Column(name = "booked_at", nullable = false)
    public LocalDateTime bookedAt;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public BookingStatus status;

    public Booking() {
        // required by JPA
    }

    public Booking(Long seminarId,
                   String participantName,
                   String participantEmail,
                   LocalDateTime bookedAt,
                   BookingStatus status) {
        this(MandantDefaults.DEFAULT_MANDANT, seminarId, null, participantName, participantEmail, bookedAt, status);
    }

    public Booking(String mandant,
                   Long seminarId,
                   Long kundeId,
                   String participantName,
                   String participantEmail,
                   LocalDateTime bookedAt,
                   BookingStatus status) {
        this.mandant = mandant;
        this.kundeId = kundeId;
        this.seminarId = seminarId;
        this.participantName = participantName;
        this.participantEmail = participantEmail;
        this.bookedAt = bookedAt;
        this.status = status;
    }
}
