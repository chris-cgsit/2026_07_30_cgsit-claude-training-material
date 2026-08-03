package at.cgs.training.seminar.api;

import at.cgs.training.seminar.service.SeminarNotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

@Provider
public class SeminarNotFoundMapper implements ExceptionMapper<SeminarNotFoundException> {

    @Override
    public Response toResponse(SeminarNotFoundException exception) {
        return Response.status(Response.Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of(
                        "error", "seminar_not_found",
                        "seminarId", String.valueOf(exception.seminarId())))
                .build();
    }
}
