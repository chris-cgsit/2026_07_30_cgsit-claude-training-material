package at.cgs.training.seminar.api;

import at.cgs.training.seminar.api.dto.BookingResponse;
import at.cgs.training.seminar.api.dto.CreateSeminarRequest;
import at.cgs.training.seminar.api.dto.SeminarResponse;
import at.cgs.training.seminar.service.BookingService;
import at.cgs.training.seminar.service.SeminarService;
import io.smallrye.common.annotation.Blocking;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.util.List;

@Path("/api/seminare")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Blocking
public class SeminarResource {

    private final SeminarService seminarService;
    private final BookingService bookingService;

    public SeminarResource(SeminarService seminarService, BookingService bookingService) {
        this.seminarService = seminarService;
        this.bookingService = bookingService;
    }

    @GET
    public List<SeminarResponse> list() {
        return seminarService.listAll();
    }

    @GET
    @Path("/{id}")
    public SeminarResponse byId(@PathParam("id") Long id) {
        return seminarService.findById(id);
    }

    @GET
    @Path("/{id}/buchungen")
    public List<BookingResponse> bookingsOfSeminar(@PathParam("id") Long id) {
        return bookingService.listForSeminar(id);
    }

    @POST
    public Response create(@Valid CreateSeminarRequest request) {
        SeminarResponse created = seminarService.create(request);
        return Response.created(URI.create("/api/seminare/" + created.id()))
                .entity(created)
                .build();
    }
}
