package at.cgs.seminar;

import java.time.LocalDate;

/**
 * Eine Buchung fuer ein Seminar.
 */
public class Booking {

    private Long id;
    private Long seminarId;
    private String participantEmail;
    private LocalDate bookedOn;

    // Absichtlich falsch: Geldbetrag als Gleitkommazahl.
    // Der checking-money-types-Skill findet das. Nicht "reparieren" --
    // es ist Uebungsmaterial.
    private double price;

    public Long getId() {
        return id;
    }

    public Long getSeminarId() {
        return seminarId;
    }

    public String getParticipantEmail() {
        return participantEmail;
    }

    public LocalDate getBookedOn() {
        return bookedOn;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
