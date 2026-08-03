package at.cgs.training.seminar.domain;

/**
 * Default tenant, used by the convenience constructors that predate multi-tenancy.
 * Kept so existing code and tests stay valid.
 */
public final class MandantDefaults {

    public static final String DEFAULT_MANDANT = "cgs";

    private MandantDefaults() {
    }
}
