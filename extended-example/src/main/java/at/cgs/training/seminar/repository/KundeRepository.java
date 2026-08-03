package at.cgs.training.seminar.repository;

import at.cgs.training.seminar.domain.Kunde;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * Every finder here is tenant-scoped on purpose. If you add one that is not,
 * it will return other tenants' customers.
 */
@ApplicationScoped
public class KundeRepository implements PanacheRepository<Kunde> {

    public List<Kunde> listForMandant(String mandant) {
        return list("mandant = ?1", Sort.by("name").and("id"), mandant);
    }

    public Kunde findByIdForMandant(String mandant, Long id) {
        return find("mandant = ?1 and id = ?2", mandant, id).firstResult();
    }

    public Kunde findByEmail(String mandant, String email) {
        return find("mandant = ?1 and lower(email) = lower(?2)", mandant, email).firstResult();
    }
}
