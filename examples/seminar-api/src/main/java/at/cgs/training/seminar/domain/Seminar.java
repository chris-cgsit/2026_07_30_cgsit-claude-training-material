package at.cgs.training.seminar.domain;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A seminar that participants can book a seat in.
 */
@Entity
@Table(name = "seminar")
public class Seminar extends PanacheEntity {

    @NotBlank
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    public String mandant;

    @NotBlank
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    public String title;

    @Size(max = 2000)
    @Column(length = 2000)
    public String description;

    @NotNull
    @Column(name = "start_date", nullable = false)
    public LocalDate startDate;

    @NotNull
    @Column(name = "end_date", nullable = false)
    public LocalDate endDate;

    @Min(1)
    @Column(name = "max_participants", nullable = false)
    public int maxParticipants;

    @NotNull
    @Positive
    @Column(name = "price_euro", nullable = false, precision = 10, scale = 2)
    public BigDecimal priceEuro;

    public Seminar() {
        // required by JPA
    }

    public Seminar(String title,
                   String description,
                   LocalDate startDate,
                   LocalDate endDate,
                   int maxParticipants,
                   BigDecimal priceEuro) {
        this(MandantDefaults.DEFAULT_MANDANT, title, description, startDate, endDate, maxParticipants, priceEuro);
    }

    public Seminar(String mandant,
                   String title,
                   String description,
                   LocalDate startDate,
                   LocalDate endDate,
                   int maxParticipants,
                   BigDecimal priceEuro) {
        this.mandant = mandant;
        this.title = title;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.maxParticipants = maxParticipants;
        this.priceEuro = priceEuro;
    }

    /**
     * Number of days the seminar runs, both boundary days included.
     */
    public long durationInDays() {
        return java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }
}
