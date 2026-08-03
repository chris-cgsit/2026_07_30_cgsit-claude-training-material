package at.cgs.training.seminarmcp;

import java.util.List;

import at.cgs.training.seminarmcp.audit.AuditReport;
import at.cgs.training.seminarmcp.audit.Finding;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The one piece of logic in this server that is worth a unit test: how a run is judged.
 * Everything else is a call to another service — that is tested by calling it.
 */
class AuditReportTest {

    @Test
    @DisplayName("Nothing checked is not the same as nothing found")
    void inconclusiveRunDoesNotPass() {
        AuditReport report = AuditReport.of("tenant-isolation",
                List.of(Finding.inconclusive("Vorbereitung", "kein zweiter Mandant vorhanden")));

        assertFalse(report.passed(), "ein Audit ohne gelaufene Probe darf nie 'passed' sein");
        assertEquals(0, report.probes());
        assertEquals(1, report.inconclusive());
        assertTrue(report.summary().contains("KEIN bestandener Audit"));
    }

    @Test
    @DisplayName("A single finding fails the whole run")
    void oneFindingFailsTheRun() {
        AuditReport report = AuditReport.of("input-validation", List.of(
                Finding.ok("A", "req", "400", 400, "ok"),
                Finding.finding("B", "req", "400", 200, "angenommen"),
                Finding.ok("C", "req", "400", 400, "ok")));

        assertFalse(report.passed());
        assertEquals(3, report.probes());
        assertEquals(1, report.failed());
    }

    @Test
    @DisplayName("Only a run with probes and no findings passes")
    void cleanRunPasses() {
        AuditReport report = AuditReport.of("tenant-isolation", List.of(
                Finding.ok("A", "req", "404", 404, "ok"),
                Finding.ok("B", "req", "404", 404, "ok")));

        assertTrue(report.passed());
        assertEquals(2, report.probes());
        assertEquals(0, report.failed());
    }
}
