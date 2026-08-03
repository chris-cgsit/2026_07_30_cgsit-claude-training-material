package at.cgs.training.seminar.mandant;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Context;

/**
 * Which tenant the current request belongs to.
 *
 * <p>The tenant arrives in the {@code X-Mandant} header. There is deliberately no
 * authentication here: this is a training project, and the point is the <em>scoping</em>,
 * not the login. Every read and write goes through this value; a query that forgets it
 * returns another tenant's data.</p>
 */
@RequestScoped
public class MandantContext {

    public static final String HEADER = "X-Mandant";
    public static final String DEFAULT = "cgs";

    @Context
    HttpHeaders headers;

    /**
     * Tenant of the current request, or {@link #DEFAULT} when the header is absent.
     */
    public String current() {
        if (headers == null) {
            return DEFAULT;
        }
        String value = headers.getHeaderString(HEADER);
        return value == null || value.isBlank() ? DEFAULT : value.trim();
    }
}
