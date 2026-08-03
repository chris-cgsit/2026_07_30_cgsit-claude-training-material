package at.cgs.training.seminar.domain;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * A person or company that books seminars.
 *
 * <p>A customer belongs to exactly one tenant. The e-mail address is unique
 * <em>within</em> a tenant, not globally: two tenants may know the same person.</p>
 */
@Entity
@Table(name = "kunde", uniqueConstraints = @UniqueConstraint(columnNames = {"mandant", "email"}))
public class Kunde extends PanacheEntity {

    @NotBlank
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    public String mandant;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    public String name;

    @NotBlank
    @Email
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    public String email;

    @Size(max = 150)
    @Column(length = 150)
    public String firma;

    @NotNull
    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt;

    public Kunde() {
        // required by JPA
    }

    public Kunde(String mandant, String name, String email, String firma, LocalDateTime createdAt) {
        this.mandant = mandant;
        this.name = name;
        this.email = email;
        this.firma = firma;
        this.createdAt = createdAt;
    }
}
