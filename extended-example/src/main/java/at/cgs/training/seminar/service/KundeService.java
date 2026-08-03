package at.cgs.training.seminar.service;

import at.cgs.training.seminar.api.dto.CreateKundeRequest;
import at.cgs.training.seminar.api.dto.KundeResponse;
import at.cgs.training.seminar.domain.Kunde;
import at.cgs.training.seminar.mandant.MandantContext;
import at.cgs.training.seminar.repository.BookingRepository;
import at.cgs.training.seminar.repository.KundeRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Application service for customers. Every method works inside the tenant of the
 * current request — there is no way to reach another tenant from here.
 */
@ApplicationScoped
public class KundeService {

    private final KundeRepository kundeRepository;
    private final BookingRepository bookingRepository;
    private final MandantContext mandant;

    public KundeService(KundeRepository kundeRepository,
                        BookingRepository bookingRepository,
                        MandantContext mandant) {
        this.kundeRepository = kundeRepository;
        this.bookingRepository = bookingRepository;
        this.mandant = mandant;
    }

    public List<KundeResponse> listAll() {
        return kundeRepository.listForMandant(mandant.current()).stream()
                .map(this::toResponse)
                .toList();
    }

    public KundeResponse findById(Long id) {
        Kunde kunde = kundeRepository.findByIdForMandant(mandant.current(), id);
        if (kunde == null) {
            throw new KundeNotFoundException(id);
        }
        return toResponse(kunde);
    }

    @Transactional
    public KundeResponse create(CreateKundeRequest request) {
        return toResponse(findOrCreate(request.name(), request.email(), request.firma()));
    }

    /**
     * Returns the customer with this e-mail in the current tenant, creating one if needed.
     * Used by the booking flow so that booking a seat also builds the customer base.
     */
    @Transactional
    public Kunde findOrCreate(String name, String email, String firma) {
        String tenant = mandant.current();
        Kunde existing = kundeRepository.findByEmail(tenant, email.trim());
        if (existing != null) {
            return existing;
        }
        Kunde kunde = new Kunde(tenant, name.trim(), email.trim(), firma, LocalDateTime.now());
        kundeRepository.persist(kunde);
        return kunde;
    }

    private KundeResponse toResponse(Kunde kunde) {
        long bookings = bookingRepository.countForKunde(kunde.mandant, kunde.id);
        return new KundeResponse(kunde.id, kunde.name, kunde.email, kunde.firma, kunde.createdAt, bookings);
    }
}
