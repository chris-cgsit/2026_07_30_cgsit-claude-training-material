package at.cgs.training.seminar.service;

import at.cgs.training.seminar.api.dto.CreateSeminarRequest;
import at.cgs.training.seminar.api.dto.SeminarResponse;
import at.cgs.training.seminar.domain.Seminar;
import at.cgs.training.seminar.mandant.MandantContext;
import at.cgs.training.seminar.repository.BookingRepository;
import at.cgs.training.seminar.repository.SeminarRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;

/**
 * Application service for the seminar catalogue.
 */
@ApplicationScoped
public class SeminarService {

    private final SeminarRepository seminarRepository;
    private final BookingRepository bookingRepository;
    private final MandantContext mandant;

    public SeminarService(SeminarRepository seminarRepository,
                          BookingRepository bookingRepository,
                          MandantContext mandant) {
        this.seminarRepository = seminarRepository;
        this.bookingRepository = bookingRepository;
        this.mandant = mandant;
    }

    public List<SeminarResponse> listAll() {
        return seminarRepository.listForMandant(mandant.current()).stream()
                .map(this::toResponse)
                .toList();
    }

    public SeminarResponse findById(Long id) {
        Seminar seminar = seminarRepository.findByIdForMandant(mandant.current(), id);
        if (seminar == null) {
            throw new SeminarNotFoundException(id);
        }
        return toResponse(seminar);
    }

    @Transactional
    public SeminarResponse create(CreateSeminarRequest request) {
        Seminar seminar = new Seminar(
                mandant.current(),
                request.title(),
                request.description(),
                request.startDate(),
                request.endDate(),
                request.maxParticipants(),
                request.priceEuro());
        seminarRepository.persist(seminar);
        return toResponse(seminar);
    }

    private SeminarResponse toResponse(Seminar seminar) {
        long booked = bookingRepository.listForSeminar(seminar.mandant, seminar.id).stream()
                .filter(booking -> booking.status.occupiesSeat())
                .count();
        return new SeminarResponse(
                seminar.id,
                seminar.title,
                seminar.description,
                seminar.startDate,
                seminar.endDate,
                seminar.durationInDays(),
                seminar.maxParticipants,
                booked,
                seminar.maxParticipants - booked,
                seminar.priceEuro);
    }
}
