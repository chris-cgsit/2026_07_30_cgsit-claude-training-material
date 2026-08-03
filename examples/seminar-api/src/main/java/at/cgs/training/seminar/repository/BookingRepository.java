package at.cgs.training.seminar.repository;

import at.cgs.training.seminar.domain.Booking;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * Tenant-scoped finders. The unscoped variants below exist for the seed data and
 * for admin tooling — application code must not use them.
 */
@ApplicationScoped
public class BookingRepository implements PanacheRepository<Booking> {

    public List<Booking> listOrderedByBookedAt() {
        return listAll(Sort.by("bookedAt").and("id"));
    }

    public List<Booking> listForSeminar(Long seminarId) {
        return list("seminarId = ?1", Sort.by("bookedAt"), seminarId);
    }

    public List<Booking> listForMandant(String mandant) {
        return list("mandant = ?1", Sort.by("bookedAt").and("id"), mandant);
    }

    public List<Booking> listForSeminar(String mandant, Long seminarId) {
        return list("mandant = ?1 and seminarId = ?2", Sort.by("bookedAt"), mandant, seminarId);
    }

    public Booking findByIdForMandant(String mandant, Long id) {
        return find("mandant = ?1 and id = ?2", mandant, id).firstResult();
    }

    public long countForKunde(String mandant, Long kundeId) {
        return count("mandant = ?1 and kundeId = ?2", mandant, kundeId);
    }
}
