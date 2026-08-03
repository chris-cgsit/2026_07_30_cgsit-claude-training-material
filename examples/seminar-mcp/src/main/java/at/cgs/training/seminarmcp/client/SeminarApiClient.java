package at.cgs.training.seminarmcp.client;

import java.util.List;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

/**
 * The one place that knows how seminar-api is reached.
 *
 * <p>Every method takes the tenant explicitly — this server has no session and
 * no ambient tenant. That is deliberate: an MCP server is called by an agent,
 * and an agent that can leave out the tenant will eventually leave it out.</p>
 */
@RegisterRestClient(configKey = "seminar-api")
public interface SeminarApiClient {

    @GET
    @Path("/api/seminare")
    List<SeminarDto> seminare(@HeaderParam("X-Mandant") String mandant);

    @GET
    @Path("/api/seminare/{id}")
    SeminarDto seminar(@HeaderParam("X-Mandant") String mandant, @PathParam("id") long id);

    @GET
    @Path("/api/buchungen")
    List<BookingDto> buchungen(@HeaderParam("X-Mandant") String mandant);

    @GET
    @Path("/api/kunden")
    List<KundeDto> kunden(@HeaderParam("X-Mandant") String mandant);

    @GET
    @Path("/api/kunden/{id}")
    KundeDto kunde(@HeaderParam("X-Mandant") String mandant, @PathParam("id") long id);

    @POST
    @Path("/api/buchungen")
    BookingDto book(@HeaderParam("X-Mandant") String mandant, CreateBookingDto request);
}
