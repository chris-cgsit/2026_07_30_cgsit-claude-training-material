package at.cgs.training.seminarmcp.tools;

import java.util.List;

import at.cgs.training.seminarmcp.client.SeminarApiClient;
import at.cgs.training.seminarmcp.client.SeminarDto;
import io.quarkiverse.mcp.server.Tool;
import io.quarkiverse.mcp.server.ToolArg;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;

import org.eclipse.microprofile.rest.client.inject.RestClient;

/**
 * Read-only tools: they answer questions about the running seminar-api.
 *
 * <p>Why these belong in an MCP server and not in a shell command: the answers are
 * <em>runtime state</em> of a service — no CLI knows this API, and the result is
 * structured data the model would otherwise have to parse out of prose.</p>
 */
public class SeminarTools {

    @Inject
    @RestClient
    SeminarApiClient api;

    /** Runtime facts. Deliberately the first tool: an agent that starts here does not guess. */
    @Tool(description = """
            Live-Zustand des laufenden seminar-api: erreichbar, welche Mandanten Daten haben,
            wie viele Seminare, Buchungen und Kunden je Mandant. Vor jeder Annahme über den
            Datenbestand aufrufen.""")
    public ProjectFacts project_facts() {
        List<TenantFacts> tenants = List.of("cgs", "akademie").stream()
                .map(this::factsFor)
                .toList();
        boolean reachable = tenants.stream().anyMatch(t -> t.error() == null);
        return new ProjectFacts(reachable, tenants);
    }

    @Tool(description = """
            Seminarkatalog eines Mandanten mit belegten und freien Plätzen.""")
    public List<SeminarDto> seminar_catalog(
            @ToolArg(description = "Mandant, z. B. 'cgs' oder 'akademie'") String mandant) {
        return api.seminare(mandant);
    }

    @Tool(description = """
            Freie Plätze eines einzelnen Seminars. Existiert das Seminar für diesen Mandanten
            nicht, ist exists=false — das ist eine Antwort, kein Fehler.""")
    public FreeSeats free_seats(
            @ToolArg(description = "Mandant, z. B. 'cgs'") String mandant,
            @ToolArg(description = "Seminar-ID") long seminarId) {
        try {
            SeminarDto seminar = api.seminar(mandant, seminarId);
            return new FreeSeats(mandant, seminarId, true, seminar.title(),
                    seminar.freeSeats() == null ? 0 : seminar.freeSeats());
        } catch (WebApplicationException e) {
            // 404 heißt hier: nicht in DIESEM Mandanten. Ob es das Seminar anderswo gibt,
            // beantwortet der Dienst bewusst nicht — und dieses Tool erfindet es nicht.
            return new FreeSeats(mandant, seminarId, false, null, 0);
        }
    }

    private TenantFacts factsFor(String mandant) {
        try {
            return new TenantFacts(mandant,
                    api.seminare(mandant).size(),
                    api.buchungen(mandant).size(),
                    api.kunden(mandant).size(),
                    null);
        } catch (Exception e) {
            return new TenantFacts(mandant, 0, 0, 0, e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    public record FreeSeats(String mandant, long seminarId, boolean exists, String title, int freeSeats) {
    }

    public record ProjectFacts(boolean reachable, List<TenantFacts> tenants) {
    }

    public record TenantFacts(String mandant, int seminare, int buchungen, int kunden, String error) {
    }
}
