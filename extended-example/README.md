# seminar-api — Übungsprojekt der Erweiterungen

Quarkus-Dienst zur Seminarverwaltung, und gleichzeitig der **Übungsplatz** für die
Erweiterungsdecks des CGS-Claude-Code-Trainings (ext-01 bis ext-05).

Kursunterlagen: <https://cgsit-train-claude.cgs.at>

Der Unterschied zu den Begleitprojekten in den Folien: **dieses hier baut wirklich.**
`mvn -o test` läuft grün, und damit lässt sich ein Ablauf von der Vorprüfung bis zur
Formatierung durchspielen, an dessen Ende belegte Tests stehen.

---

## Losfahren

```bash
mvn -o test          # alle Tests, offline
mvn -o quarkus:dev   # Dienst auf http://localhost:8080
bash verify.sh       # prüft die Bauform der Konfiguration und den Build
```

`-o` ist Absicht: alle Abhängigkeiten liegen im lokalen Maven-Cache, das Projekt braucht
kein Netz.

```bash
curl -s localhost:8080/seminars
curl -s -H 'X-Mandant: acme' localhost:8080/seminars
```

---

## Worum es fachlich geht

Ein **Seminar** hat Titel, Zeitraum, Preis und eine Obergrenze (`maxParticipants`).
Ein **Kunde** kann buchen. Eine **Buchung** verbindet beide und wird abgelehnt, wenn das
Seminar voll ist. Alles ist **mandantenfähig**: der Mandant kommt im Header `X-Mandant`
(Vorgabe `cgs`).

Die drei geprüften Regeln stehen in [`CLAUDE.md`](CLAUDE.md). Die wichtigste:
**der Mandant gehört in jede Abfrage** — eine Abfrage ohne ihn liefert die Daten eines
anderen Mandanten.

---

## Der Ablauf, an dem geübt wird: `/implement`

Das Kernstück. Ein Skill, der eine Änderung durch **sieben Schritte mit Gates** führt:

| Schritt | Kriterium |
|---|---|
| 1 Vorprüfung | Arbeitsbaum sauber, Aufgabe klein genug, Regeln gelesen |
| 2 Test zuerst | der neue Test ist **rot** — ein Test, der sofort grün ist, misst nichts |
| 3 Umsetzung | ein Schritt, nicht fünf |
| 4 Unit-Test | `mvn -o test` Exit 0, **alle** Tests |
| 5 Code-Review | durch den `code-reviewer`-Subagenten, nicht durch dieselbe Instanz |
| 6 Formatierung | `tools/check-format.py` Exit 0 |
| 7 Abschluss | was geändert wurde, Review-Befunde, Zahl der Durchläufe, was offen bleibt |

```
/implement Ein Endpunkt, der die freien Plaetze eines Seminars liefert.
```

**Drei Stellen sind bewusst unbequem, und sie sind der ganze Zweck:** der Test muss vorher
rot sein, das Review macht ein anderer, und jeder Schritt endet mit einem Exit-Code.
„Sieht gut aus" ist kein Gate — ein Gate ist etwas, das Nein sagen kann, ohne müde zu werden.

### Die zwei Gates zum Anfassen

```bash
python3 tools/check-conventions.py          # lesbar fuer Menschen
python3 tools/check-conventions.py --json   # maschinenlesbar fuer Skills
python3 tools/check-format.py               # Tabulatoren, Zeilenlänge, Leerzeichen
python3 tools/check-format.py --fix         # behebt, was eindeutig ist
```

Beide enden mit **Exit 1**, wenn sie etwas finden.

**Die Ausgangslage ist bewusst asymmetrisch:** Das **Format-Gate ist grün**, das
**Konventions-Gate rot**. Ein Formatprüfer, der vom ersten Tag an aus fremden Gründen
anschlägt, erzieht dazu, ihn zu ignorieren — er soll nur rot werden, wenn *eure* Änderung
etwas einführt. Die zwei Befunde des Konventions-Gates sind dagegen Absicht und sind die
Übung; mehr dazu unten.

`--fix` behebt nur, was eindeutig ist: Tabulatoren, Leerzeichen am Zeilenende, doppelte
Leerzeilen, fehlende Schlusszeile. **Zeilenlängen behebt es nicht** — wo umgebrochen wird, ist
eine inhaltliche Entscheidung. `--fix` allein bringt das Gate also nicht zwangsläufig auf
grün; das war beim Bauen der Fall und ist der Grund, warum die Ausgangslage einmal
aufgeräumt wurde.

### Der Vertrag des Konventions-Gates

Ein Gate, das ein Skill aufruft, braucht eine **zugesagte Rückgabe** — sonst muss der
Aufrufer Text parsen und rät bei jeder Änderung neu. `--json` schreibt genau ein Objekt:

```json
{
  "gate": "conventions",
  "exit": 1,
  "geprueft": 26,
  "verstoesse": [
    {
      "regel": "mandant",
      "datei": "at/cgs/training/seminar/repository/SeminarRepository.java",
      "zeile": 19,
      "gefunden": "return list(\"startDate > ?1\", Sort.by(\"startDate\"), date);",
      "erwartet": "der Mandant gehoert in JEDE Abfrage -- sonst liefert die Abfrage fremde Daten"
    }
  ]
}
```

`exit` ist `0` sauber, `1` Verstöße, `2` Aufruffehler. **Auch bei `2` kommt gültiges JSON** —
dann mit einem Feld `fehler` und leerem `verstoesse`. Der Aufrufer muss nie raten, ob er JSON
bekommt.

Wer diesen Vertrag verarbeitet, ist der Skill `checking-conventions`: er liest
`verstoesse[]`, unterscheidet nach `regel`, behebt **einen** Verstoß pro Durchlauf und hört
erst auf, wenn `exit` auf `0` steht.

> **Zur Formatierung:** In einem echten Projekt nimmt man Spotless oder das
> `formatter-maven-plugin`. Hier steht bewusst ein eigenes, abhängigkeitsfreies Skript:
> beide Plugins müssen beim ersten Lauf aus dem Netz geladen werden, und dieses Projekt soll
> offline funktionieren. Nebeneffekt für den Kurs: der Prüfer ist **lesbar**.

---

## Was noch drinliegt

Die Beispiele der Erweiterungsdecks, hier an einem Projekt, das baut.

### Skills (`.claude/skills/`)

| Skill | Variante | Beobachtungsweg |
|---|---|---|
| `implement` | Ablauf mit Gates | siehe oben |
| `summarizing-endpoints` | nichts gesetzt | zieht ohne Nennung |
| `drafting-release-notes` | `disable-model-invocation` | steht **nicht** in der Skill-Liste, nur `/`-Aufruf startet ihn |
| `java-conventions` | `user-invocable: false` + `paths` | nicht im `/`-Menü, lädt erst bei einer Java-Datei |
| `finding-validations` | `context: fork`, `background: false` | `/context` vor und nach dem Lauf |
| `surveying-test-gaps` | Fork im Hintergrund | Ergebnis kommt als Benachrichtigung |
| `counting-endpoints` | `allowed-tools` mit `${CLAUDE_SKILL_DIR}` | läuft **ohne** Freigabedialog |
| `checking-conventions` | Checkliste mit Feedback-Loop | erster Lauf rot, dann grün |
| `changing-endpoints` | bedingter Ablauf | nur ein Zweig wird gelesen |
| `reviewing-with-template` | strenges Ausgabe-Template | Antwort ist genau die Vorlage |
| `coding-conventions` | Entscheidungshilfe **vor** dem Schreiben | Schicht, Mandant, Geldtyp — bevor die Klasse entsteht |
| `helper` | Anti-Pattern-Sammlung | zieht **nicht** — das ist der Punkt |

#### Aus dem CGS-Scaffold übernommen

Diese sechs stammen unverändert aus `cgsit-claude-scaffold` und sind **nicht** für die
Erweiterungsdecks gebaut, sondern der Bestand, den CGS in echten Projekten benutzt. Sie sind
hier, damit das Übungsprojekt zeigt, wie sich ein Projekt tatsächlich aufstellt.

| Skill | Wofür |
|---|---|
| `rfcs` | RFCs anlegen und durch die Status führen, mit Intake-Interview und Gates an jedem Übergang |
| `architecture-reviewer` | Analyse-, Design- und Closeout-Review — wird vom `rfcs`-Skill an drei Stellen aufgerufen |
| `doc-initializer` | füllt die Doku-Vorlagen unter `docs/` im Interview |
| `commit` | Commit-Nachricht nach Konvention |
| `tag` | Release-Tag mit Struktur |
| `test-generator` | Tests zu vorhandenem Code erzeugen |

**Der `rfcs`-Skill ist parametrisiert.** Ganz oben in seiner `SKILL.md` steht eine Tabelle
*Projekt-Konfiguration*, die die Platzhalter des Scaffolds auflöst — für dieses Projekt:
**kein Ticketsystem** (ein RFC ist eine Datei plus eine Zeile im Index) und **kein Deploy**
(ein Merge macht nichts live, ein RFC bleibt bis zum geprüften Deploy auf *In Review*).

**Was ein Wechsel des Ticketsystems kostet** — nachgezählt, nicht geschätzt:

| Ziel | Aufwand |
|---|---|
| **none** (hier) | nur die Tabelle. Alle Ticket-Schritte entfallen |
| **GitHub** | nur die Tabelle. Die drei `gh`-Stellen im Skill passen bereits |
| **Jira o. a.** | die Tabelle **plus drei Stellen**: `allowed-tools` im Frontmatter, der Erzeugungsbefehl, und das Schlüsselformat in der Kopfzeile (`PROJ-123` statt `owner/repo#7`) |

Der Skill sagt das selbst an der betreffenden Stelle: *„Adapt the command to the actual
ticket tool."* Genau **drei** Zeilen von 254 sind GitHub-spezifisch — das ist der Grund,
warum derselbe Skill bei verschiedenen Kunden laufen kann.

Was dazugehört: [`.claude/skills/rfcs/TEMPLATE.md`](.claude/skills/rfcs/TEMPLATE.md),
[`docs/rfcs/README.md`](docs/rfcs/README.md) als Index und
[`docs/rfc-planning-discipline.md`](docs/rfc-planning-discipline.md) mit den Regeln dahinter.

> Die fünf Dateien unter `docs/` (Architektur, Tech-Stack, Testing, Entwickler-Leitfaden,
> Produktüberblick) sind **absichtlich noch Vorlagen mit `[TODO]`**. Sie sind der Eingang für
> `/doc-initializer`, der sie im Interview füllt — das ist eine Übung, kein Rückstand.

### Subagenten (`.claude/agents/`)

| Agent | Zeigt | Beobachtungsweg |
|---|---|---|
| `code-reviewer` | `memory: project` | zweiter Lauf kennt die Befunde des ersten |
| `debugger` | enger Prompt, `tools` **mit** `Edit` | derselbe Aufbau, ein Werkzeug Unterschied |
| `api-developer` | `skills:` vorladen | kennt die Konventionen ohne zu suchen |
| `db-reader` | `hooks:` im Frontmatter | ein `curl -X POST` wird mit Exit 2 geblockt, ein `GET` läuft |
| `no-nesting` | `disallowedTools: Agent` | delegiert nicht, arbeitet selbst |

**Zwei Fallen, die das Projekt absichtlich zeigt.** `memory` schaltet `Read`, `Write` und
`Edit` automatisch dazu — `code-reviewer` ist ohne Schreibwerkzeuge definiert und kann
trotzdem schreiben. Und bei Subagenten heißt es `disallowedTools`, bei Skills
`disallowed-tools`; ein verwechseltes Feld wird stillschweigend ignoriert. `verify.sh` prüft
beide Schreibweisen.

### Lebenszyklus

`.claude/settings.json` registriert `SubagentStart` (nur für `db-reader`) und `SubagentStop`
(für jeden). Beide schreiben eine Zeile nach `data/lifecycle.log` — Verbindung auf,
Verbindung zu.

> **Claude Code muss *in diesem Verzeichnis* gestartet werden.** Hooks aus
> `.claude/settings.json` werden aus dem aktuellen Arbeitsverzeichnis geladen, ohne Rückgriff
> nach oben. Aus einem Elternverzeichnis heraus feuert hier nichts.

---

## Die absichtlichen Fehler

`verify.sh` prüft, dass sie **vorhanden bleiben**. Wer sie repariert, macht das
Übungsmaterial kaputt — arbeitet also in einer Kopie oder einem Branch.

**Im Java-Code:** zwei Repository-Methoden ohne Mandanten-Einschränkung —
`SeminarRepository.listStartingAfter` und `BookingRepository.listForSeminar(Long)`.

Beide sind **unbenutzt**: `listForSeminar` hat eine Überladung *mit* Mandant, die die
Aufrufer verwenden. Es ist also **kein aktives Datenleck**, sondern toter Code, der eines
würde, sobald ihn jemand benutzt — eine Falle für die nächste Person. Genau deshalb bleiben
sie stehen: das Konventions-Gate findet sie, und im Review lässt sich die interessantere
Frage stellen, ob man toten Code repariert oder löscht.

**Formatierung:** keine. Die elf Verstöße im Bestand (überwiegend zu lange Zeilen im
`SeedDataInitializer`) wurden einmalig aufgeräumt, damit das Gate am Anfang grün ist.

**Im Skill `helper`:** sieben Anti-Patterns — vage Beschreibung, dreistufige Verweiskette,
Windows-Pfade, Voodoo-Konstanten, zu viele Optionen, zeitabhängige Angabe, wechselnde
Begriffe. Nur **einer** davon macht ihn unsichtbar. Welcher, ist die Übung.

---

## Prüfen

```bash
bash verify.sh
```

Acht Abschnitte: Werkzeuge · Frontmatter der Skills und Subagenten gegen die dokumentierte
Feldliste · Ausführbarkeit der Hooks · dass das `db-reader`-Gate wirklich blockt ·
`settings.json` · dass die absichtlichen Fehler noch da sind · dass beide Gates anschlagen ·
`mvn -o test`.

**Was `verify.sh` nicht kann:** beurteilen, ob ein Skill im Gespräch zieht. Das entscheidet
das Modell anhand der Beschreibung, und das kann nur ein Mensch beobachten — über die Spalten
„Beobachtungsweg" oben.

---

© CGS IT Solutions GmbH
