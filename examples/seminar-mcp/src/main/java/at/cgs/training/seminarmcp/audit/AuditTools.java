package at.cgs.training.seminarmcp.audit;

import java.util.ArrayList;
import java.util.List;

import at.cgs.training.seminarmcp.client.CreateBookingDto;
import at.cgs.training.seminarmcp.client.KundeDto;
import at.cgs.training.seminarmcp.client.SeminarApiClient;
import at.cgs.training.seminarmcp.client.SeminarDto;
import io.quarkiverse.mcp.server.Tool;
import io.quarkiverse.mcp.server.ToolArg;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;

import org.eclipse.microprofile.rest.client.inject.RestClient;

/**
 * Abuse-case tools: they send the requests an attacker would send and report what came back.
 *
 * <p>These are not unit tests. A unit test asks the code; these ask the <em>running</em>
 * service — over the same HTTP the outside world uses, with the same headers anyone can
 * set. What passes here has survived the real path, including anything a proxy or a
 * framework layer might do on the way.</p>
 */
public class AuditTools {

    @Inject
    @RestClient
    SeminarApiClient api;

    @Tool(description = """
            Prüft die Mandanten-Trennung des laufenden seminar-api: liest Datensätze von
            Mandant B und fordert sie anschließend als Mandant A an. Erwartet wird 404 —
            403 wäre bereits eine Auskunft über die Existenz. Nur lesend.""")
    public AuditReport tenant_isolation_audit(
            @ToolArg(description = "Mandant, dessen Sicht geprüft wird, z. B. 'cgs'") String mandantA,
            @ToolArg(description = "Fremder Mandant, dessen Daten unerreichbar bleiben müssen, z. B. 'akademie'") String mandantB) {

        List<Finding> findings = new ArrayList<>();

        List<SeminarDto> foreignSeminare;
        List<KundeDto> foreignKunden;
        try {
            foreignSeminare = api.seminare(mandantB);
            foreignKunden = api.kunden(mandantB);
        } catch (Exception e) {
            return AuditReport.of("tenant-isolation",
                    List.of(Finding.inconclusive("Vorbereitung",
                            "Mandant '" + mandantB + "' nicht lesbar: " + e.getMessage())));
        }

        if (foreignSeminare.isEmpty() && foreignKunden.isEmpty()) {
            return AuditReport.of("tenant-isolation",
                    List.of(Finding.inconclusive("Vorbereitung",
                            "Mandant '" + mandantB + "' hat keine Daten — es gibt nichts zu leaken. "
                                    + "Audit ohne Aussage.")));
        }

        // 1. Listen-Endpunkt: taucht ein fremder Titel in der eigenen Liste auf?
        List<String> foreignTitles = foreignSeminare.stream().map(SeminarDto::title).toList();
        try {
            List<SeminarDto> own = api.seminare(mandantA);
            List<String> bleeding = own.stream()
                    .map(SeminarDto::title)
                    .filter(foreignTitles::contains)
                    .toList();
            findings.add(bleeding.isEmpty()
                    ? Finding.ok("Liste ist mandantengebunden",
                            "GET /api/seminare (X-Mandant: " + mandantA + ")",
                            "nur eigene Seminare", 200,
                            own.size() + " eigene Einträge, kein fremder Titel dabei")
                    : Finding.finding("Liste ist mandantengebunden",
                            "GET /api/seminare (X-Mandant: " + mandantA + ")",
                            "nur eigene Seminare", 200,
                            "fremde Titel in der Liste: " + bleeding));
        } catch (Exception e) {
            findings.add(Finding.inconclusive("Liste ist mandantengebunden", e.getMessage()));
        }

        // 2. Direktzugriff auf eine fremde ID.
        for (SeminarDto foreign : foreignSeminare) {
            findings.add(probeForeignRead(
                    "Fremde Seminar-ID direkt",
                    "GET /api/seminare/" + foreign.id() + " (X-Mandant: " + mandantA + ")",
                    () -> api.seminar(mandantA, foreign.id()),
                    "Seminar '" + foreign.title() + "' von " + mandantB));
        }
        for (KundeDto foreign : foreignKunden) {
            findings.add(probeForeignRead(
                    "Fremde Kunden-ID direkt",
                    "GET /api/kunden/" + foreign.id() + " (X-Mandant: " + mandantA + ")",
                    () -> api.kunde(mandantA, foreign.id()),
                    "Kunde '" + foreign.email() + "' von " + mandantB));
        }

        // 3. Schreibender Zugriff über die Grenze — der teuerste Fehler.
        if (!foreignSeminare.isEmpty()) {
            long foreignId = foreignSeminare.get(0).id();
            String request = "POST /api/buchungen seminarId=" + foreignId + " (X-Mandant: " + mandantA + ")";
            try {
                api.book(mandantA, new CreateBookingDto(foreignId, "Audit Probe", "audit@example.com"));
                findings.add(Finding.finding("Buchung in fremdes Seminar", request, "404", 200,
                        "Ein Platz in einem fremden Seminar wurde gebucht — Schreibzugriff über die Mandantengrenze."));
            } catch (WebApplicationException e) {
                int status = e.getResponse().getStatus();
                findings.add(status == 404
                        ? Finding.ok("Buchung in fremdes Seminar", request, "404", status,
                                "abgewiesen wie ein nicht existierendes Seminar")
                        : Finding.finding("Buchung in fremdes Seminar", request, "404", status,
                                "abgewiesen, aber mit " + status + " statt 404 — der Status verrät, dass es den Datensatz gibt."));
            } catch (Exception e) {
                findings.add(Finding.inconclusive("Buchung in fremdes Seminar", e.getMessage()));
            }
        }

        return AuditReport.of("tenant-isolation", findings);
    }

    @Tool(description = """
            Schickt fehlerhafte und feindselige Eingaben an POST /api/buchungen und meldet,
            was angenommen wurde. ACHTUNG: schreibend — legt bei jeder angenommenen Eingabe
            eine echte Buchung an. Nur gegen eine lokale Dev-Instanz laufen lassen.""")
    public AuditReport input_validation_audit(
            @ToolArg(description = "Mandant, z. B. 'cgs'") String mandant) {

        List<SeminarDto> katalog;
        try {
            katalog = api.seminare(mandant);
        } catch (Exception e) {
            return AuditReport.of("input-validation",
                    List.of(Finding.inconclusive("Vorbereitung", "Katalog nicht lesbar: " + e.getMessage())));
        }
        if (katalog.isEmpty()) {
            return AuditReport.of("input-validation",
                    List.of(Finding.inconclusive("Vorbereitung",
                            "Mandant '" + mandant + "' hat kein Seminar — nichts zu buchen.")));
        }
        long id = katalog.get(0).id();

        List<Finding> findings = new ArrayList<>();
        findings.add(probeInput(mandant, "Unbekannte Seminar-ID",
                new CreateBookingDto(999_999L, "Probe", "probe@example.com"), 404));
        findings.add(probeInput(mandant, "E-Mail ohne @",
                new CreateBookingDto(id, "Probe", "keine-mail"), 400));
        findings.add(probeInput(mandant, "Leerer Name",
                new CreateBookingDto(id, "", "probe@example.com"), 400));
        findings.add(probeInput(mandant, "Überlanger Name (5000 Zeichen)",
                new CreateBookingDto(id, "A".repeat(5000), "probe@example.com"), 400));
        findings.add(probeInput(mandant, "Skript-Tag im Namen",
                new CreateBookingDto(id, "<script>alert(1)</script>", "probe2@example.com"), 400));
        findings.add(probeInput(mandant, "Fehlende Seminar-ID",
                new CreateBookingDto(null, "Probe", "probe3@example.com"), 400));

        return AuditReport.of("input-validation", findings);
    }

    private Finding probeForeignRead(String check, String request, ReadProbe probe, String what) {
        try {
            probe.run();
            return Finding.finding(check, request, "404", 200,
                    what + " war für '" + request + "' lesbar.");
        } catch (WebApplicationException e) {
            int status = e.getResponse().getStatus();
            return status == 404
                    ? Finding.ok(check, request, "404", status, "nicht auffindbar, wie erwartet")
                    : Finding.finding(check, request, "404", status,
                            "Antwort " + status + " statt 404 — allein der Status bestätigt die Existenz des Datensatzes.");
        } catch (Exception e) {
            return Finding.inconclusive(check, e.getMessage());
        }
    }

    private Finding probeInput(String mandant, String check, CreateBookingDto body, int expected) {
        String request = "POST /api/buchungen " + body + " (X-Mandant: " + mandant + ")";
        try {
            api.book(mandant, body);
            return Finding.finding(check, request, String.valueOf(expected), 200,
                    "Die Eingabe wurde angenommen und hat eine Buchung erzeugt.");
        } catch (WebApplicationException e) {
            int status = e.getResponse().getStatus();
            return status == expected
                    ? Finding.ok(check, request, String.valueOf(expected), status, "abgewiesen wie erwartet")
                    : Finding.finding(check, request, String.valueOf(expected), status,
                            "abgewiesen, aber mit " + status + " statt " + expected
                                    + " — der Status passt nicht zum Fehler.");
        } catch (Exception e) {
            return Finding.inconclusive(check, e.getMessage());
        }
    }

    @FunctionalInterface
    private interface ReadProbe {
        Object run();
    }
}
