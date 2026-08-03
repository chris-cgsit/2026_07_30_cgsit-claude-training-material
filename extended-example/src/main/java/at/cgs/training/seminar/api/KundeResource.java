package at.cgs.training.seminar.api;

import at.cgs.training.seminar.api.dto.CreateKundeRequest;
import at.cgs.training.seminar.api.dto.KundeResponse;
import at.cgs.training.seminar.service.KundeService;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * Customers of the current tenant. The tenant comes from the {@code X-Mandant}
 * header, never from the path or the payload.
 */
@Path("/api/kunden")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class KundeResource {

    private final KundeService kundeService;

    public KundeResource(KundeService kundeService) {
        this.kundeService = kundeService;
    }

    @GET
    public List<KundeResponse> list() {
        return kundeService.listAll();
    }

    @GET
    @Path("/{id}")
    public KundeResponse byId(@PathParam("id") Long id) {
        return kundeService.findById(id);
    }

    @POST
    public Response create(@Valid CreateKundeRequest request) {
        KundeResponse created = kundeService.create(request);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }
}
