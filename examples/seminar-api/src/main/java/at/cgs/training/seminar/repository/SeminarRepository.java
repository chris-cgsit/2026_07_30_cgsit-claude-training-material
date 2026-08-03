package at.cgs.training.seminar.repository;

import at.cgs.training.seminar.domain.Seminar;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class SeminarRepository implements PanacheRepository<Seminar> {

    public List<Seminar> listOrderedByStartDate() {
        return listAll(Sort.by("startDate").and("id"));
    }

    public List<Seminar> listStartingAfter(LocalDate date) {
        return list("startDate > ?1", Sort.by("startDate"), date);
    }

    public List<Seminar> listForMandant(String mandant) {
        return list("mandant = ?1", Sort.by("startDate").and("id"), mandant);
    }

    public Seminar findByIdForMandant(String mandant, Long id) {
        return find("mandant = ?1 and id = ?2", mandant, id).firstResult();
    }
}
