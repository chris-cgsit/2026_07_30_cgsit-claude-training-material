package at.cgs.seminar;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/bookings")
@Produces(MediaType.APPLICATION_JSON)
public class BookingResource {

    private final BookingService service = new BookingService();

    @GET
    public List<Booking> list() {
        return service.findAll();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response create(Booking booking) {
        Booking created = service.create(booking);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }
}
