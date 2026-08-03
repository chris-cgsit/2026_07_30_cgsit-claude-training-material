package at.cgs.training.seminarmcp.audit;

/**
 * One probe and its outcome.
 *
 * @param check       what was probed, e.g. "cross-tenant read"
 * @param request     the concrete request, readable enough to reproduce by hand
 * @param expected    what a correctly scoped service must answer
 * @param httpStatus  what it actually answered
 * @param verdict     {@link Verdict}
 * @param detail      why this verdict — never empty for LEAK
 */
public record Finding(String check,
                      String request,
                      String expected,
                      int httpStatus,
                      Verdict verdict,
                      String detail) {

    public static Finding ok(String check, String request, String expected, int status, String detail) {
        return new Finding(check, request, expected, status, Verdict.OK, detail);
    }

    public static Finding finding(String check, String request, String expected, int status, String detail) {
        return new Finding(check, request, expected, status, Verdict.FINDING, detail);
    }

    public static Finding inconclusive(String check, String detail) {
        return new Finding(check, "-", "-", 0, Verdict.INCONCLUSIVE, detail);
    }

    public enum Verdict {
        /** The probe was answered the way a correctly scoped service must answer. */
        OK,
        /** The probe was answered differently than a correct service must answer it —
         *  data crossed a boundary, or a hostile input was accepted. */
        FINDING,
        /** The probe could not be run — missing precondition, service unreachable. */
        INCONCLUSIVE
    }
}
