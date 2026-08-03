package at.cgs.training.seminar.api;

import at.cgs.training.seminar.service.KundeNotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

/**
 * A customer of another tenant must look exactly like a customer that does not
 * exist: 404, same body, no hint that the record lives elsewhere.
 */
@Provider
public class KundeNotFoundMapper implements ExceptionMapper<KundeNotFoundException> {

    @Override
    public Response toResponse(KundeNotFoundException exception) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("message", exception.getMessage()))
                .build();
    }
}
