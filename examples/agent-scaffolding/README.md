# agent-scaffolding — die Skill-Varianten als laufende Beispiele

Begleitmaterial zum Erweiterungsdeck **ext-01 Skills** und zur Übung dazu.
Belegkette für alle Aussagen: `docs/recherche/skills-frontmatter.md` im Repo-Wurzelverzeichnis.

**Der Zweck dieses Projekts:** Jede Skill-Variante liegt hier **als laufender Skill**, und
jede macht einen **beobachtbaren** Unterschied. Ein Skill, dessen Wirkung man nicht sehen
kann, lehrt nichts.

---

## Was hier drin liegt

```
agent-scaffolding/
  src/main/java/at/cgs/seminar/   Material zum Lesen und Ändern (siehe Warnung unten)
  .claude/skills/                 zehn Skills, einer pro Variante
  verify.sh                       statische Prüfung, ohne Netz und ohne Claude Code
  TRAINER-broken.md               Auflösung zum kaputten Skill — nicht an Teilnehmer:innen
```

> **Das Java-Material ist nicht baubar.** Es gibt kein `pom.xml` und kein
> Testverzeichnis. Die Dateien sind Lese- und Änderungsmaterial, nichts zum Kompilieren —
> so bleibt das Projekt ohne Maven-Abhängigkeiten und ohne Pflegeaufwand. Wer `mvn`
> erwartet, sucht `examples/seminar-api`.

---

## Die zehn Skills und wie man sieht, dass sie wirken

| Skill | Variante | Beobachtungsweg |
|---|---|---|
| `summarizing-endpoints` | nichts gesetzt, Vorgabe | „Welche Endpunkte hat das Projekt?" fragen — der Skill zieht, **ohne** dass sein Name fällt |
| `drafting-release-notes` | `disable-model-invocation: true` | steht **nicht** in der Skill-Liste (siehe unten) und wird nie von selbst geladen. Nur `/drafting-release-notes` startet ihn |
| `java-conventions` | `user-invocable: false` + `paths:` | erscheint **nicht** im `/`-Menü. Lädt erst, wenn eine Datei unter `src/**/*.java` angefasst wird — vorher nicht in `/context` |
| `finding-validations` | `context: fork`, `agent: Explore`, `background: false` | `/context` vor und nach dem Lauf vergleichen: die durchsuchten Dateien tauchen im Hauptkontext **nicht** auf. Der Zug wartet auf das Ergebnis |
| `surveying-test-gaps` | wie oben, aber ohne `background` | läuft im Hintergrund; das Ergebnis kommt als Benachrichtigung, nicht im auslösenden Zug |
| `counting-endpoints` | `allowed-tools` mit `${CLAUDE_SKILL_DIR}` | das Skript läuft **ohne Freigabedialog**. Zum Gegentest die `allowed-tools`-Zeile entfernen: dann fragt Claude Code nach |
| `checking-conventions` | Workflow mit Checkliste und Feedback-Loop | der Prüfer ist beim **ersten** Lauf rot (zwei gepflanzte Verstöße) und wird erst nach zwei Änderungen grün. Der Skill nennt am Ende die Zahl der Durchläufe |
| `changing-endpoints` | bedingter Ablauf, zwei Zweigdateien | nur `create.md` **oder** `edit.md` wird gelesen — im Transkript sichtbar, welche |
| `reviewing-with-template` | strenges Ausgabe-Template | die Antwort hat genau die drei Abschnitte der Vorlage, keine Einleitung |
| `helper` | Anti-Pattern-Sammlung | zieht **nicht**. Das ist der Punkt — Material für die Übung |

### Der Beleg, der sich beim Bauen von selbst ergeben hat

Als dieses Verzeichnis entstand, hat Claude Code die neuen Skills sofort eingelesen und
aufgelistet — **neun von zehn**. Gefehlt hat genau `drafting-release-notes`, weil
`disable-model-invocation: true` nicht nur das Auslösen durch das Modell verhindert, sondern
**auch seine Beschreibung aus dem Kontext hält**.

Das ist die beste Demonstration des Punktes, die es gibt: Ein solcher Skill kostet im
Ruhezustand **nichts**. Im Kurs lässt sich das nachstellen, indem man den Skill anlegt und
`/context` betrachtet.

---

## Prüfen

```bash
bash verify.sh
```

Geprüft wird die **Bauform**: Frontmatter-Felder gegen die dokumentierte Liste,
Verweistiefe, Ausführbarkeit der Skripte, und dass die absichtlichen Fehler noch da sind.
Läuft ohne Netz und ohne Claude Code.

**Was `verify.sh` nicht prüfen kann:** ob ein Skill im Gespräch tatsächlich zieht. Das
entscheidet das Modell anhand der Beschreibung, und das kann nur ein Mensch beobachten —
über die Spalte „Beobachtungsweg" oben.

---

## Die absichtlichen Fehler

Zwei Sorten, beide gewollt. `verify.sh` **prüft, dass sie noch vorhanden sind** — wer sie
repariert, macht das Material kaputt.

**Im Java-Code** (Material für `checking-conventions`):

| Datei | Verstoß |
|---|---|
| `Booking.java` | Geldbetrag als `double` statt `BigDecimal` |
| `BookingService.java` | Ausgabe über `System.out` in `src/main` |

Beide verstoßen gegen Regeln, die der Skill `java-conventions` aufschreibt — und der Prüfer
`validate-conventions.py` erzwingt. Eine Wahrheit, zwei Verweise: die Regel steht **einmal**,
im Skill; der Prüfer wiederholt sie nicht in Prosa, sondern in Code.

**Im Skill `helper`** (Material für die Übung): vage Beschreibung, dreistufige
Verweiskette, Windows-Pfade, unbegründete Konstanten, fünf Optionen ohne Vorgabe,
zeitabhängige Angabe, wechselnde Begriffe. Die vollständige Liste steht in
`TRAINER-broken.md` — die Datei gehört **nicht** in die Hände der Teilnehmer:innen, sonst
ist die Übung erledigt, bevor sie beginnt.

---

## Die fünf Subagenten

Sie liegen bewusst in **diesem** Projekt und nicht in einem eigenen: `skills:` lädt
Skill-*Inhalt* in einen Subagenten, und das lässt sich nur zeigen, wenn beides nebeneinander
liegt.

| Agent | Variante | Beobachtungsweg |
|---|---|---|
| `code-reviewer` | `memory: project` | nach dem **ersten** Lauf existiert `.claude/agent-memory/code-reviewer/MEMORY.md`. Der **zweite** Lauf kennt die Befunde des ersten |
| `debugger` | enger Prompt, `tools` **mit** `Edit` | derselbe Aufbau wie `code-reviewer`, ein Werkzeug Unterschied — und daraus folgt der ganze Verwendungszweck |
| `api-developer` | `skills: [java-conventions]` | er nennt die Konventionen, **ohne** vorher danach zu suchen: kein Grep, kein Read auf den Skill |
| `db-reader` | `hooks:` im Frontmatter | ihn ein `UPDATE` ausführen lassen. Der Aufruf wird mit Exit-Code 2 geblockt, die Meldung steht im Transkript. Ein `SELECT` läuft |
| `no-nesting` | `disallowedTools: Agent` | er delegiert auch bei großen Aufgaben nicht, sondern arbeitet sie selbst ab |

### Zwei Fallen, die das Projekt absichtlich zeigt

**`memory` schaltet Schreibwerkzeuge dazu.** `code-reviewer` hat `tools: Read, Grep, Glob,
Bash` — bewusst ohne `Edit` und `Write`. Trotzdem *kann* er schreiben: bei aktivem
Gedächtnis werden `Read`, `Write` und `Edit` automatisch aktiviert, damit der Agent seine
Gedächtnisdateien pflegen kann. Ein „nur lesender" Agent ist er damit **nicht** mehr. Wer
das nicht will, verzichtet auf `memory`.

**Bei Agenten heißen die Werkzeugfelder anders als bei Skills.** `disallowedTools` in
Binnenmajuskel beim Subagenten, `disallowed-tools` mit Bindestrich beim Skill. Ein
verwechseltes Feld wird stillschweigend ignoriert — `verify.sh` prüft beides gegen die
dokumentierte Liste.

---

## Lebenszyklus: Verbindung auf, Verbindung zu

`.claude/settings.json` registriert zwei Hooks:

| Ereignis | Matcher | Wirkung |
|---|---|---|
| `SubagentStart` | `^db-reader$` | schreibt `START` nach `data/lifecycle.log` |
| `SubagentStop` | keiner | schreibt `STOP` — für **jeden** Subagenten |

Der Unterschied ist der Lehrpunkt: der Start-Hook ist gezielt, der Stop-Hook fängt alles.
In einem echten Projekt stünde dort Verbindungsaufbau und Aufräumen.

Der Matcher ist mit `^` und `$` **verankert**. Unverankert wäre er ein regulärer Ausdruck
und `db-reader` würde auch `prod-db-reader` treffen.

> **Diese Hooks feuern nur, wenn Claude Code *in diesem Verzeichnis* gestartet wird.**
> Hooks aus `.claude/settings.json` werden aus dem aktuellen Arbeitsverzeichnis geladen,
> ohne Rückgriff auf Elternverzeichnisse. Wer Claude Code im Repo-Wurzelverzeichnis startet
> und hierher navigiert, sieht **nichts** im Log — und sucht den Fehler an der falschen
> Stelle. Also: `cd examples/agent-scaffolding && claude`.

Die Frontmatter-Hooks des `db-reader` brauchen zusätzlich, dass der
**Workspace-Trust-Dialog** für diesen Ordner bestätigt ist. Bis dahin läuft der Agent, aber
seine Hooks werden übersprungen und ein Fehler landet im Debug-Log — das Gate wirkt dann
**nicht**. Ein guter Moment, um im Kurs über Vertrauensgrenzen zu sprechen.

---

## Keine `permissions` in der settings.json

Bewusst so: die Skript-Freigabe steht in `allowed-tools` **im Skill**, nicht in einer
Projektregel. Eine Projektregel würde den beobachtbaren Unterschied bei
`counting-endpoints` zerstören — dann liefe das Skript ohne Dialog, aber aus dem falschen
Grund. `verify.sh` prüft, dass keine `permissions` hineingerutscht sind.

---

## Was hier noch fehlt

Nichts mehr aus AP 1 und AP 8. Die Übung dazu (AP 3) entsteht separat unter
`exercises/`.
