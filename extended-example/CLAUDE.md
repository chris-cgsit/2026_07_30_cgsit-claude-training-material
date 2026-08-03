# CLAUDE.md

Quarkus-Dienst zur Seminarverwaltung. Übungsprojekt für die Erweiterungsdecks des
CGS-Claude-Code-Trainings.

## Bauen

```bash
mvn -o test          # alle Tests
mvn -o quarkus:dev   # Dienst auf http://localhost:8080
```

`-o` ist Absicht: alles liegt im lokalen Maven-Cache, das Projekt läuft **offline**.

## Fachlichkeit

Ein **Seminar** hat Titel, Zeitraum, Preis und eine Obergrenze (`maxParticipants`).
Ein **Kunde** kann buchen. Eine **Buchung** verbindet beide und wird abgelehnt, wenn das
Seminar voll ist. Alles ist mandantenfähig.

## Die drei Regeln

Maschinell geprüft: `python3 tools/check-conventions.py`

**1. Der Mandant gehört in jede Abfrage.** Er kommt im Header `X-Mandant` (Vorgabe `cgs`) und
liegt in `MandantContext`. Eine Abfrage ohne ihn liefert die Daten eines anderen Mandanten.
Das ist eine Querschnittsregel — sie wird beim Erweitern zuerst vergessen. Wer eine
Repository-Methode hinzufügt, nimmt den Mandanten mit, auch wenn sie zunächst nur intern
benutzt wird.

**2. Geld ist `BigDecimal`**, nie `double` oder `float`.

**3. Kein `System.out` und kein `System.err`** in `src/main`. Logging über den Logger.

## Schichten

```
api/          Endpunkte und DTOs, keine Fachlogik
service/      Fachlogik, kennt kein jakarta.ws.rs
repository/   Abfragen -- hier gilt Regel 1 besonders
domain/       Entitäten
mandant/      MandantContext
tools/        die Gates
```

`*Resource` trägt HTTP, `*Service` die Fachlogik, `*Repository` die Abfragen. Fachobjekte
ohne Suffix: `Seminar`, nicht `SeminarEntity`.

## Die zwei Gates

```bash
python3 tools/check-conventions.py          # lesbar
python3 tools/check-conventions.py --json   # für Skills, mit zugesagter Rückgabe
python3 tools/check-format.py               # Format
python3 tools/check-format.py --fix         # behebt, was eindeutig ist
```

Beide enden mit **Exit 1**, wenn sie etwas finden. Der Vertrag von `--json` steht im
Kopfkommentar des Skripts.

**Ausgangslage im Bestand:** Das Format-Gate ist **grün**. Das Konventions-Gate ist
**rot** — mit zwei Befunden, die absichtlich dort sind. Sie sind Übungsmaterial, und
`verify.sh` prüft, dass sie bleiben.

## Wie hier gearbeitet wird

Für eine Änderung gibt es einen Ablauf, und er ist ein Skill: **`/implement`**. Sieben
Schritte von der Vorprüfung bis zur Formatierung, jeder mit einem Exit-Code als Kriterium.

Was hier sonst liegt und wozu, steht in `README.md`.

## Zwei Dinge, die man wissen muss

**Claude Code in *diesem* Verzeichnis starten.** Hooks aus `.claude/settings.json` werden aus
dem aktuellen Arbeitsverzeichnis geladen, ohne Rückgriff nach oben. Aus einem
Elternverzeichnis heraus feuert hier nichts.

**Die absichtlichen Fehler nicht reparieren.** Wer üben will, arbeitet in einem Branch oder
einer Kopie — `verify.sh` schlägt an, wenn das Material verschwindet. Welche Fehler das sind,
steht in `README.md`.
