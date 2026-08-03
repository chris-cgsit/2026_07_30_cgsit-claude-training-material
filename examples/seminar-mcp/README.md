# seminar-mcp

Ein **eigener MCP-Server** (Model Context Protocol) für `seminar-api` — klein genug, um ihn im
Kurs gemeinsam von der leeren Datei weg zu bauen, echt genug, um damit einen Fehler zu finden.

Er tut zwei Dinge:

1. **Auskunft geben** — Laufzeitzustand des Dienstes: welche Mandanten Daten haben, wie der
   Katalog aussieht, wie viele Plätze frei sind.
2. **Prüfen** — Missbrauchsfälle gegen den **laufenden** Dienst schicken und melden, was
   zurückkam: Mandanten-Trennung und Eingabevalidierung.

## Warum das ein MCP-Server ist und kein Skill und kein Shell-Kommando

Die Entscheidungsregel aus Modul 8b lautet: **erst die Lücke bestimmen, dann die Ebene wählen.**

| | |
|---|---|
| **Erreichbarkeit** | `seminar-api` ist eine laufende HTTP-API, kein CLI. Es gibt kein Kommando, das Claude Code aufrufen könnte. |
| **Modell-Wissen** | Diese API steht in keinem Trainingsdatensatz. Ohne Beschreibung kennt das Modell weder Pfade noch den `X-Mandant`-Header. |
| **Antwortform** | Die Audits liefern **strukturierte Befunde**, keine Prosa. Aus `curl`-Ausgabe geparst wäre jedes Feld eine Fehlerquelle. |
| **Zustand** | Der Server hält die Verbindung und kann mehrstufig prüfen: erst Fremddaten lesen, dann damit angreifen. Ein einzelner Kommandoaufruf kann das nicht. |

Der ehrliche Gegentest: **`free_seats` allein rechtfertigt keinen Server.** Das wäre ein `curl`
in einem Skill. Erst die Audit-Tools — mehrstufig, strukturiert, gegen eine API, die kein CLI
kennt — machen den Server sinnvoll. Wer nur `free_seats` braucht, hat die falsche Ebene gewählt.

Und der Preis steht dagegen: **jeder aktive Server vermietet Kontext.** Die fünf Tool-Definitionen
liegen in *jeder* Runde im Fenster, auch wenn keins davon aufgerufen wird. Deshalb hier bewusst
fünf Tools und nicht fünfzehn.

## Bauen und starten

Voraussetzung: **JDK 21**, **Maven 3.9+** — und ein **laufendes `seminar-api`**.

```bash
# Terminal 1 — der Dienst, der geprüft wird
cd ../seminar-api && mvn quarkus:dev

# Terminal 2 — der MCP-Server
mvn package
```

Der Server wird **nicht** dauerhaft selbst gestartet: Bei stdio-Transport startet **der Client**
den Prozess und redet über stdin/stdout mit ihm.

## Ohne Claude Code testen: `probe.sh`

```bash
./probe.sh                                              # Handshake + Tool-Liste
./probe.sh project_facts
./probe.sh free_seats '{"mandant":"cgs","seminarId":1}'
./probe.sh tenant_isolation_audit '{"mandantA":"cgs","mandantB":"akademie"}'
```

Das Skript spricht dasselbe JSON-RPC wie jeder MCP-Client. Wenn im Kurs „`/mcp` zeigt meinen
Server nicht" auftritt, trennt es die beiden möglichen Ursachen in einem Schritt: Läuft
`probe.sh`, liegt es am Client oder an der Registrierung — läuft es nicht, am Server.

## In Claude Code registrieren

```bash
claude mcp add seminar --scope local -- \
  java -jar "$PWD/target/quarkus-app/quarkus-run.jar"
```

`--scope local` legt den Eintrag in `~/.claude.json` ab: nur für diese Person, nur für dieses
Projekt, **nicht** im Repository. Für einen Server, den das ganze Team braucht, wäre `--scope
project` richtig — dann landet er in einer eingecheckten `.mcp.json` (Vorlage:
`mcp.json.example`). Prüfen mit `/mcp`.

> **Bewusst nicht getan:** In diesem Schulungs-Repository liegt **keine** aktive `.mcp.json`.
> Sonst wäre der Server in jeder Session jeder Person aktiv, die am Kursmaterial arbeitet —
> und würde Kontext kosten, ohne je gebraucht zu werden. Ein Server gehört dorthin, wo er
> gebraucht wird, nicht dorthin, wo er beeindruckt.

## Die Tools

| Tool | Art | Was es tut |
|------|-----|------------|
| `project_facts` | lesend | Erreichbarkeit und Datenbestand je Mandant. Das Tool gegen Annahmen. |
| `seminar_catalog(mandant)` | lesend | Katalog mit belegten und freien Plätzen |
| `free_seats(mandant, seminarId)` | lesend | Freie Plätze; `exists=false`, wenn das Seminar diesem Mandanten nicht gehört |
| `tenant_isolation_audit(mandantA, mandantB)` | lesend | Liest Daten von B und fordert sie als A an. Erwartet **404** |
| `input_validation_audit(mandant)` | **schreibend** | Schickt feindselige Eingaben an `POST /api/buchungen` |

### Zwei Dinge, die die Audit-Tools bewusst anders machen

**404 statt 403 ist die Erwartung.** Ein `403 Forbidden` auf einen fremden Datensatz bestätigt
dessen Existenz — das ist bereits die Auskunft, die nicht gegeben werden darf. Der Audit wertet
deshalb auch ein „korrekt abgewiesen, aber mit 403" als Befund.

**„Nichts geprüft" ist kein bestandener Audit.** Fehlt der zweite Mandant, sind alle Befunde
`INCONCLUSIVE` und `passed` bleibt `false`. Ein Prüfwerkzeug, das bei fehlenden Voraussetzungen
grün meldet, ist gefährlicher als gar keins — genau dafür gibt es `AuditReportTest`.

## Was das Werkzeug gefunden hat (2026-07-26)

Beim ersten Lauf gegen `seminar-api`:

| Befund | Ausgang |
|--------|---------|
| E-Mail ohne `@` antwortete **500** statt 400 | **behoben** — `@Email` fehlte an der API-Grenze; `Kunde.email` hatte die Regel, die Anfrage nicht, also schlug erst Hibernate beim Persistieren zu. Regressionstest in `BookingResourceTest`. |
| Skript-Tag im Teilnehmernamen wird **angenommen und gespeichert** | **offen, absichtlich** — Material für Modul 9 |

Der erste Befund ist die eigentliche Pointe dieses Beispiels: **16 grüne Tests haben ihn nicht
gesehen**, weil sie nur gültige Eingaben schickten. Gefunden hat ihn ein Werkzeug, das den
Dienst wie ein Angreifer angesprochen hat — über HTTP, mit falschen Werten, gegen die laufende
Instanz.

## Aufbau

```
src/main/java/at/cgs/training/seminarmcp/
  client/   SeminarApiClient + DTOs   — die einzige Stelle, die seminar-api kennt
  tools/    SeminarTools              — lesende Tools
  audit/    AuditTools, AuditReport, Finding — die Prüf-Tools und ihr Urteil
```

`@Tool` macht aus einer Methode ein Tool, `@ToolArg` beschreibt einen Parameter — das JSON-Schema
für den Client entsteht daraus beim **Bauen**, nicht zur Laufzeit. Die `description` ist kein
Kommentar: **sie allein** entscheidet, ob das Modell das Tool im richtigen Moment zieht.

## Stolperfallen

1. **stdout gehört dem Protokoll.** Eine einzige Log-Zeile auf stdout, und der Client bricht die
   Verbindung ab. Deshalb steht in `application.properties` `quarkus.log.console.enable=false`
   und die Logs gehen nach `seminar-mcp.log`. Das ist die häufigste Ursache für einen
   selbstgebauten stdio-Server, der „einfach nicht auftaucht".
2. **Rückgabetypen.** `int` als Rückgabetyp lässt die Extension den Build abbrechen
   (`Unsupported return type`). Ein `record` ist ohnehin die bessere Antwort — `free_seats`
   liefert deshalb `exists` statt eines `-1`.
3. **Versionen.** `quarkus-mcp-server-stdio` **1.6.1** ist die höchste Version auf der
   Quarkus-**3.20-LTS**-Linie, auf der `seminar-api` steht. Die aktuelle `2.0.0.Beta3` verlangt
   Quarkus 3.33 — für den Kurs ein unnötiges Risiko.
   *(geprüft am 2026-07-26 gegen repo1.maven.org)*
4. **`input_validation_audit` schreibt.** Es legt bei jeder angenommenen Eingabe eine echte
   Buchung an. Gegen die H2-Instanz im Arbeitsspeicher ist das folgenlos — ein Neustart stellt
   den Ausgangszustand her. Gegen etwas anderes gehört es nicht gerichtet.

## Hinweis für Teilnehmer:innen

Dieser Server ist **absichtlich klein**. Die Übung ist nicht, ihn nachzubauen, sondern ihn zu
**erweitern** — und dabei jedes Mal die Frage zu beantworten, die am Anfang dieser Datei steht:
Rechtfertigt dieses eine Tool eine dauerhafte Kontext-Miete? Bei den meisten Ideen lautet die
ehrliche Antwort nein.
