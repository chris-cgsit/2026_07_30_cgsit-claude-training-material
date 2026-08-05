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

## Die Berechtigungen in `.claude/settings.json`

Drei Listen, und die Reihenfolge entscheidet: **`deny` schlägt `ask` schlägt `allow`.** Der
erste Treffer gewinnt, die Spezifität einer Regel ändert daran nichts. Zwei Folgen, die man
beim ersten eigenen Regelsatz falsch erwartet:

- Ein breites `deny` kann **keine Ausnahme tragen**. Wer Ausnahmen braucht, schreibt das `deny`
  enger — oder nimmt einen Hook.
- Ein treffendes `ask` fragt auch dann, wenn ein engeres `allow` denselben Aufruf erlaubt.

**Warum `git push` auf `ask` steht und nicht auf `deny`:** Man braucht es gelegentlich wirklich.
Ein `deny` müsste man jedes Mal herausnehmen — und irgendwann nimmt man es nicht wieder hinein.

**Warum `Bash(*)` hier fehlt:** Diese Datei ist eingecheckt. Wer das Repository klont, bekommt
sie mit. Ein `Bash(*)` im `allow` würde jedem, der es öffnet, jeden Shell-Befehl ohne Rückfrage
erlauben.

**Die Domainlisten sind zwei verschiedene Dinge:**

- `WebFetch(domain:…)` im `deny` betrifft **nur das WebFetch-Werkzeug**. Gegen `curl` in einem
  Bash-Befehl wirkt es nicht — die Doku sagt das ausdrücklich.
- `sandbox.network.deniedDomains` betrifft **jeden Prozess** in der Sandbox, also auch `curl`,
  `wget` und jedes Kind eines Befehls.

Die gesperrten Ziele sind Webhook-Fänger, Tunnel, Paste-Dienste und URL-Kürzer — die üblichen
Endpunkte einer Exfiltration nach einer Indirect Prompt Injection. Sie stehen auf **keiner**
Malware-Liste, weil es legitime Dienste sind; die eingebaute Prüfung von Claude Code fängt sie
deshalb nicht.

Die Kürzer sind der eigene Fall: Eine Domainregel prüft den **Hostnamen**, nicht das Ziel
dahinter. Ein `bit.ly`-Link hängt damit jede Allowlist aus.

### Die Sandbox steht hier, ist aber aus

`sandbox.enabled` ist `false`. Der Block zeigt die Form, ohne dass hier etwas anspringt:

- **Sie braucht einen nicht-privilegierten Benutzer.** Als root schlägt die seccomp-Stufe an
  ihrem verschachtelten User-Namespace fehl — und dann bricht **jeder** Bash-Befehl ab, statt
  wie dokumentiert ungesandboxt weiterzulaufen. In einem Container ein toter Arbeitsplatz.
- **Zwei Schalter wirken aus dieser Datei ohnehin nicht.** `strictAllowlist` und
  `filesystem.disabled` werden aus einer Projekt-`settings.json` **nicht gelesen**, nur aus den
  Benutzer- oder Managed-Settings. Das ist Absicht: Ein geklontes fremdes Repository darf die
  Grenze nicht lockern. Deshalb stehen sie hier **nicht** drin.
- `allowedDomains` dagegen werden über alle Ebenen **verkettet** — ein Projekt darf ergänzen,
  nicht ersetzen.

### Wenn ihr die Datei ändert

`settings.json` verträgt **keine Kommentare**. Ein `//` macht sie ungültig, und dann gilt
**keine einzige** Einstellung daraus — auch die Hooks nicht. Es scheitert **still**, ohne
Fehlermeldung beim Start. Nach jeder Änderung:

```bash
jq -e . .claude/settings.json
```

## Zwei Dinge, die man wissen muss

**Claude Code in *diesem* Verzeichnis starten.** Hooks aus `.claude/settings.json` werden aus
dem aktuellen Arbeitsverzeichnis geladen, ohne Rückgriff nach oben. Aus einem
Elternverzeichnis heraus feuert hier nichts.

**Die absichtlichen Fehler nicht reparieren.** Wer üben will, arbeitet in einem Branch oder
einer Kopie — `verify.sh` schlägt an, wenn das Material verschwindet. Welche Fehler das sind,
steht in `README.md`.
