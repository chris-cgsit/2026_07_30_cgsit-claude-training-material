package at.cgs.training.seminar.api;

import at.cgs.training.seminar.api.dto.BookingResponse;
import at.cgs.training.seminar.api.dto.CreateBookingRequest;
import at.cgs.training.seminar.service.BookingService;
import io.smallrye.common.annotation.Blocking;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.util.List;

@Path("/api/buchungen")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Blocking
public class BookingResource {

    private final BookingService bookingService;

    public BookingResource(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GET
    public List<BookingResponse> list() {
        return bookingService.listAll();
    }

    @POST
    public Response book(@Valid CreateBookingRequest request) {
        BookingResponse created = bookingService.book(request);
        return Response.created(URI.create("/api/buchungen/" + created.id()))
                .entity(created)
                .build();
    }
}
