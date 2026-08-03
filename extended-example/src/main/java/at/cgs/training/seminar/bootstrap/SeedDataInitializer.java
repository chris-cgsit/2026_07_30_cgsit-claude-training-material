package at.cgs.training.seminar.bootstrap;

import at.cgs.training.seminar.domain.Booking;
import at.cgs.training.seminar.domain.BookingStatus;
import at.cgs.training.seminar.domain.Kunde;
import at.cgs.training.seminar.domain.Seminar;
import at.cgs.training.seminar.repository.BookingRepository;
import at.cgs.training.seminar.repository.KundeRepository;
import at.cgs.training.seminar.repository.SeminarRepository;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Fills the in-memory database with a small demo catalogue on startup.
 * Runs only when the database is still empty.
 */
@ApplicationScoped
public class SeedDataInitializer {

    private static final Logger LOG = Logger.getLogger(SeedDataInitializer.class);

    private final SeminarRepository seminarRepository;
    private final BookingRepository bookingRepository;
    private final KundeRepository kundeRepository;

    public SeedDataInitializer(SeminarRepository seminarRepository,
                               BookingRepository bookingRepository,
                               KundeRepository kundeRepository) {
        this.seminarRepository = seminarRepository;
        this.bookingRepository = bookingRepository;
        this.kundeRepository = kundeRepository;
    }

    /**
     * Attaches the seeded bookings to the seeded customers by e-mail address.
     */
    private void linkBookingsToCustomers() {
        bookingRepository.listAll().forEach(booking -> {
            Kunde kunde = kundeRepository.findByEmail(booking.mandant, booking.participantEmail);
            if (kunde != null) {
                booking.kundeId = kunde.id;
            }
        });
    }

    @Transactional
    void onStart(@Observes StartupEvent event) {
        if (seminarRepository.count() > 0) {
            return;
        }

        LocalDate today = LocalDate.now();

        Seminar architecture = new Seminar(
                "Clean Architecture kompakt",
                "Layering, Ports and Adapters, and where the business rules really belong.",
                today.plusWeeks(3),
                today.plusWeeks(3).plusDays(1),
                6,
                new BigDecimal("1290.00"));

        Seminar java = new Seminar(
                "Modern Java in Practice",
                "Records, sealed types, pattern matching and virtual threads in production code.",
                today.plusWeeks(6),
                today.plusWeeks(6).plusDays(2),
                12,
                new BigDecimal("1790.00"));

        Seminar testing = new Seminar(
                "Testing Legacy Systems",
                "Characterization tests, seams and refactoring under a missing safety net.",
                today.plusWeeks(9),
                today.plusWeeks(9).plusDays(1),
                10,
                new BigDecimal("1150.00"));

        Seminar cloud = new Seminar(
                "Container und Cloud Basics",
                "Images, registries, health checks and the twelve factors that matter.",
                today.plusWeeks(12),
                today.plusWeeks(12).plusDays(2),
                16,
                new BigDecimal("1490.00"));

        seminarRepository.persist(architecture, java, testing, cloud);

        LocalDateTime bookedAt = LocalDateTime.now().minusDays(4);
        bookingRepository.persist(
                new Booking(
                        architecture.id,
                        "Anna Berger",
                        "anna.berger@example.com",
                        bookedAt,
                        BookingStatus.CONFIRMED
                ),
                new Booking(
                        architecture.id,
                        "Bernd Ostermann",
                        "b.ostermann@example.com",
                        bookedAt.plusHours(2),
                        BookingStatus.CONFIRMED
                ),
                new Booking(
                        architecture.id,
                        "Clara Denk",
                        "clara.denk@example.com",
                        bookedAt.plusHours(5),
                        BookingStatus.RESERVED
                ),
                new Booking(
                        architecture.id,
                        "Dominik Pucher",
                        "d.pucher@example.com",
                        bookedAt.plusDays(1),
                        BookingStatus.RESERVED
                ),
                new Booking(
                        architecture.id,
                        "Elena Fuchs",
                        "elena.fuchs@example.com",
                        bookedAt.plusDays(1).plusHours(3),
                        BookingStatus.CANCELLED
                ),
                new Booking(
                        java.id,
                        "Florian Steiner",
                        "f.steiner@example.com",
                        bookedAt.plusDays(2),
                        BookingStatus.CONFIRMED
                ),
                new Booking(
                        java.id,
                        "Gabriele Hofer",
                        "g.hofer@example.com",
                        bookedAt.plusDays(2).plusHours(1),
                        BookingStatus.RESERVED
                ),
                new Booking(
                        testing.id,
                        "Hannes Lindner",
                        "hannes.lindner@example.com",
                        bookedAt.plusDays(3),
                        BookingStatus.RESERVED
                ));

        // Customers for the default tenant. Bookings above carry the same e-mail addresses,
        // so the customer base and the booking history line up.
        LocalDateTime registered = LocalDateTime.now().minusMonths(2);
        Kunde anna = new Kunde("cgs", "Anna Berger", "anna.berger@example.com", "Berger Software GmbH", registered);
        Kunde bernd = new Kunde("cgs", "Bernd Ostermann", "b.ostermann@example.com", null, registered.plusDays(3));
        Kunde clara = new Kunde("cgs", "Clara Denk", "clara.denk@example.com",
                "Denk Consulting", registered.plusDays(9));
        kundeRepository.persist(anna, bernd, clara);
        linkBookingsToCustomers();

        // A SECOND tenant with its own catalogue and its own customer — deliberately using
        // the same e-mail address as one "cgs" customer. Anything that leaks across tenants
        // becomes visible here.
        Seminar akademieKurs = new Seminar(
                "akademie",
                "Grundlagen Projektmanagement",
                "Belongs to the second tenant. Must never show up for tenant cgs.",
                today.plusWeeks(4),
                today.plusWeeks(4).plusDays(1),
                20,
                new BigDecimal("890.00"));
        seminarRepository.persist(akademieKurs);
        kundeRepository.persist(new Kunde("akademie", "Anna Berger",
                "anna.berger@example.com", "Akademie Nord", registered));

        LOG.infof("Seed data ready: %d seminars, %d bookings, %d customers across 2 tenants.",
                seminarRepository.count(), bookingRepository.count(), kundeRepository.count());
        LOG.infof("Seeded %d seminars and %d bookings",
                seminarRepository.count(), bookingRepository.count());
    }
}
