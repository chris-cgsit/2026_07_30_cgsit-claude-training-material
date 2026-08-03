# Claude Code Training — Kursmaterial

Alles, was ihr aus der 3-tägigen Claude-Code-Schulung der CGS IT Solutions GmbH mitnehmt,
in einem Repository.

## Holen

```bash
git clone https://github.com/chris-cgsit/2026_07_30_cgsit-claude-training-material.git
```

Ohne git geht es auch: auf der [Releases-Seite](../../releases) unter *Assets* das
**Source code (zip)** herunterladen und auspacken.

> **Zwei Versionsnummern, und sie meinen Verschiedenes.** Das *Paket* hat eine eigene
> Nummer (1.0.0, 1.1.0, …) — sie zählt, wie oft dieses Repository neu gepackt wurde.
> Der *Kursinhalt* darin trägt die Version der Folien, hier **v0.11.5**; sie steht
> auch in jeder Fußzeile. Wer prüfen will, ob er den aktuellen Stand hat, vergleicht
> die Kursversion — nicht die Paketversion.

## Was hier liegt

| Verzeichnis | Was drin ist |
|---|---|
| [`folien/`](folien/) | Die Foliensätze — Übersicht, 23 Decks und das Quiz |
| [`examples/`](examples/) | Die Begleitprojekte, an denen im Kurs gearbeitet wurde |
| [`extended-example/`](extended-example/) | `seminar-api` im **agentenfähigen Endzustand** |
| [`cgs-plugin/`](cgs-plugin/) | Das Beispiel-Plugin `cgs-demo` samt Katalog |

---

## folien/ — die Folien, auch ohne Internet

```
folien/index.html      <- hier anfangen: Übersicht aller Kapitel
```

Im Browser öffnen, per Doppelklick. **Es wird kein Server und keine Verbindung gebraucht** —
reveal.js, die Icon-Schrift und die Diagramm-Bibliothek liegen unter
`folien/slides/assets/vendor/` im Repository. Navigation mit den Pfeiltasten, Übersicht
über die Taste `Esc`.

Dieselben Folien stehen online unter <https://cgsit-train-claude.cgs.at> — dort immer in
der neuesten Fassung. Die Kopie hier ist der Stand vom Kurs.

Das Quiz liegt unter `folien/quiz/index.html`.

## examples/ — die Begleitprojekte

| Projekt | Stack | Wofür |
|---|---|---|
| `seminar-api` | Quarkus, Java 21 | Der Dienst, der den Kurs begleitet |
| `legacy-playground` | plain Java, testfrei | Refactoring und Security-Reviews |
| `polyglot-contrast` | Python 3, nur stdlib | Erkundung eines fremden Stacks |
| `seminar-mcp` | Python | Ein eigener MCP-Server für `seminar-api` |
| `seminar-workflow` | Java | Ein Feature durch den ganzen Phasen-Workflow |
| `agent-scaffolding` | Java | Die Skill-Varianten als laufende Beispiele |
| `permissions-demo` | Konfiguration | Berechtigungsregeln zum Anfassen |

```bash
cd examples/seminar-api && mvn test      # muss grün sein
```

Voraussetzung für die Java-Projekte: **JDK 21+** und **Maven 3.9+**.

## extended-example/ — dasselbe Projekt, agentenfähig ausgebaut

`extended-example/` ist derselbe Dienst wie `examples/seminar-api` — mit allem, was ein
Agent braucht, um darin zu arbeiten:

- `.claude/` mit Skills, Subagenten, Hooks, einer Rule und `settings.json`
- `docs/` mit Architektur, Tech-Stack, Testvorgaben und einer RFC-Vorlage
- `tools/` mit den Prüfskripten, die die Hooks aufrufen, dazu `verify.sh`

**Der Vergleich der beiden ist der Lernstoff.** `examples/seminar-api` zeigt einen Dienst,
der läuft; `extended-example/` zeigt denselben Dienst so vorbereitet, dass ein Agent ihn
versteht und die Grenzen einhält.

```bash
cd extended-example && mvn -o test       # offline, ohne Netz
```

## cgs-plugin/ — das Beispiel-Plugin

`cgs-demo` bündelt einen Skill, einen Subagenten, einen Befehl, Hooks und einen
MCP-Anschluss in **einem** installierbaren Paket.

Aus diesem Verzeichnis heraus installieren:

```
/plugin marketplace add ./cgs-plugin
/plugin install cgs-demo
```

Der Katalog liegt zusätzlich öffentlich — so wird ein Plugin im Alltag verteilt:

```
/plugin marketplace add chris-cgsit/cgsit-claude-plugins
```

---

## Zum Weiterarbeiten

Die drei Beispiel-Repositories haben ein Eigenleben und werden dort weiter gepflegt:

- <https://github.com/chris-cgsit/cgsit-claude-training-ext> — `extended-example/`
- <https://github.com/chris-cgsit/cgsit-claude-plugins> — `cgs-plugin/`

Was hier liegt, ist eine **Kopie vom Kursstand**. Änderungen darin gehen verloren, wenn das
Material aktualisiert wird — arbeitet in einer eigenen Kopie oder direkt in den Repositories
oben.

---

## Lizenz

**Keine Lizenz erklärt** — damit gilt das gesetzliche Urheberrecht, alle Rechte vorbehalten.

Das Material steht euch für eure Arbeit und eure Weiterbildung zur Verfügung: lesen,
ausprobieren, im eigenen Projekt anwenden, Codeteile übernehmen. Was **nicht** ohne
Rücksprache geht, ist die Weiterverbreitung der Unterlagen als solche — etwa als eigener
Kurs oder als Download auf einer anderen Seite. Im Zweifel bei CGS IT Solutions anfragen.

Dasselbe gilt für die beiden Verzeichnisse, die aus eigenen Repositories stammen
(`extended-example/`, `cgs-plugin/`) — auch dort ist keine Lizenz erklärt.

© 2026 CGS IT Solutions GmbH — Claude Code Training v0.11.5
