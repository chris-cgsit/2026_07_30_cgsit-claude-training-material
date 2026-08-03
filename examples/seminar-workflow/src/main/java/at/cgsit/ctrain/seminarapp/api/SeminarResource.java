package at.cgsit.ctrain.seminarapp.api;

import at.cgsit.ctrain.seminarapp.Seminar;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/seminare")
public class SeminarResource {

    public record FreiePlaetzeAntwort(int kapazitaet, int gebucht, int freiePlaetze, boolean ausgebucht) {
    }

    @GET
    @Path("/freie-plaetze")
    @Produces(MediaType.APPLICATION_JSON)
    public FreiePlaetzeAntwort freiePlaetze(@QueryParam("kapazitaet") int kapazitaet,
                                            @QueryParam("gebucht") int gebucht) {
        return new FreiePlaetzeAntwort(
                kapazitaet,
                gebucht,
                Seminar.freiePlaetze(kapazitaet, gebucht),
                Seminar.istAusgebucht(kapazitaet, gebucht));
    }
}
