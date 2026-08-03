package at.cgs.training.seminarmcp.audit;

import java.util.List;

/**
 * The result of one audit run.
 *
 * <p>{@code passed} is true only when at least one probe ran and none was flagged. An audit
 * that could not run anything reports {@code passed = false} with every finding
 * INCONCLUSIVE — "nothing found" and "nothing checked" must never look alike.</p>
 */
public record AuditReport(String audit,
                          boolean passed,
                          int probes,
                          int failed,
                          int inconclusive,
                          List<Finding> findings,
                          String summary) {

    public static AuditReport of(String audit, List<Finding> findings) {
        int flagged = (int) findings.stream().filter(f -> f.verdict() == Finding.Verdict.FINDING).count();
        int open = (int) findings.stream().filter(f -> f.verdict() == Finding.Verdict.INCONCLUSIVE).count();
        int ran = findings.size() - open;
        boolean passed = ran > 0 && flagged == 0;
        String summary = ran == 0
                ? "Nichts geprüft — Voraussetzungen fehlen. Das ist KEIN bestandener Audit."
                : flagged == 0
                        ? ran + " Probe(n) gelaufen, keine Beanstandung."
                        : flagged + " von " + ran + " Probe(n) sind beanstandet.";
        return new AuditReport(audit, passed, ran, flagged, open, findings, summary);
    }
}
