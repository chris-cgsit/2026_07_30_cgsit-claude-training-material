package at.cgs.training.seminar.service;

import at.cgs.training.seminar.api.dto.BookingResponse;
import at.cgs.training.seminar.api.dto.CreateBookingRequest;
import at.cgs.training.seminar.domain.Booking;
import at.cgs.training.seminar.domain.BookingStatus;
import at.cgs.training.seminar.domain.Kunde;
import at.cgs.training.seminar.domain.Seminar;
import at.cgs.training.seminar.mandant.MandantContext;
import at.cgs.training.seminar.repository.BookingRepository;
import at.cgs.training.seminar.repository.SeminarRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Application service for bookings.
 */
@ApplicationScoped
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SeminarRepository seminarRepository;
    private final KundeService kundeService;
    private final MandantContext mandant;

    public BookingService(BookingRepository bookingRepository,
                          SeminarRepository seminarRepository,
                          KundeService kundeService,
                          MandantContext mandant) {
        this.bookingRepository = bookingRepository;
        this.seminarRepository = seminarRepository;
        this.kundeService = kundeService;
        this.mandant = mandant;
    }

    public List<BookingResponse> listAll() {
        return bookingRepository.listForMandant(mandant.current()).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<BookingResponse> listForSeminar(Long seminarId) {
        return bookingRepository.listForSeminar(mandant.current(), seminarId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public BookingResponse book(CreateBookingRequest request) {
        String tenant = mandant.current();
        Seminar seminar = seminarRepository.findByIdForMandant(tenant, request.seminarId());
        if (seminar == null) {
            throw new SeminarNotFoundException(request.seminarId());
        }

        // Booking a seat also builds the customer base: known e-mail wins, otherwise a new customer.
        Kunde kunde = kundeService.findOrCreate(
                request.participantName(), request.participantEmail(), null);

        Booking booking = new Booking(
                tenant,
                seminar.id,
                kunde.id,
                request.participantName().trim(),
                request.participantEmail().trim(),
                LocalDateTime.now(),
                BookingStatus.RESERVED);
        bookingRepository.persist(booking);

        return toResponse(booking);
    }

    private BookingResponse toResponse(Booking booking) {
        Seminar seminar = seminarRepository.findByIdForMandant(booking.mandant, booking.seminarId);
        String seminarTitle = seminar == null ? null : seminar.title;
        return new BookingResponse(
                booking.id,
                booking.seminarId,
                seminarTitle,
                booking.participantName,
                booking.participantEmail,
                booking.bookedAt,
                booking.status,
                booking.kundeId);
    }
}
