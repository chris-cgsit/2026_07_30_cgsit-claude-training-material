# seminar-workflow — ein Produktions-Workflow in klein

Ausgangsstand für die Kurseinheit **„ein Feature durch den ganzen Workflow"**.
Das Projekt ist bewusst winzig: zwei Klassen, zwei Tests,
keine Datenbank. Geübt wird nicht das Programmieren, sondern der **Ablauf**.

## Was hier abgebildet ist

Die vereinfachte Fassung eines Ablaufs, der in einem echten Produktprojekt
läuft — dort 23 Schritte mit Issue-Tracker, CI und Deploy, hier sechs Phasen
mit Markdown-Dateien.
Übertragbar ist das **2D-Modell**: horizontale Phasen × vertikale
Wahrheits-Baselines, an jeder Kreuzung ein Artefakt und ein Gate.

| # | Phase | Artefakt | Gate |
|---|-------|----------|------|
| 1 | Ticket | `tasks/tickets/T-NNN-*.md` | — |
| 2 | Analyse | `docs/rfcs/NNN-*.md`, `Draft` | — |
| 3 | Review | Review-Notiz, `In Review` | Hook: Notiz mit Datum |
| 3a | Design-Freigabe | gesetzter Haken, `In Progress` | **Mensch** entscheidet, Hook prüft |
| 4 | Umsetzung | Code + Test | `mvn -q test` grün |
| 5 | Closeout | `Done` + `tasks/lessons.md` | Hook: Closeout-Notiz |
| 6 | Deploy | `release/<version>/` | Build grün, sonst wird nichts kopiert |

**Weggelassen:** GitHub, Issues, Pull Requests, CI, Docker, Datenbank.
Ticket = Markdown, Persistenz = Speicher, „Merge" = Commit.

## Die Bausteine

| Was | Wo | Wozu |
|-----|-----|------|
| 2 Rules | `.claude/rules/` | `java-conventions` überall, `api-rules` nur für Resource-Klassen |
| 4 Skills | `.claude/skills/` | `/rfc` für Phase 2, 3, 3a, 5 · `/implement` für Phase 4 · `/ship` für Test und Commit · `/deploy` für Phase 6 |
| 1 Subagent | `.claude/agents/` | `architecture-reviewer` — urteilt, ändert nichts |
| 2 Hooks | `.claude/hooks/` | `no-system-out.sh` · `rfc-gate.py` |

Beide Hooks sind `PostToolUse`: Sie **melden**, sie verhindern nicht.
Das ist Absicht und selbst Lehrstoff.

## Loslegen

```bash
git clone https://github.com/chris-cgsit/ctrain-seminar-workflow ~/kurs/seminar-workflow
cd ~/kurs/seminar-workflow

mvn -q test                       # muss grün sein
```

> **Arbeitet auf einem eigenen Zweig**, damit `main` euer Rückfallpunkt bleibt:
> `git switch -c mein-durchlauf`. `git reset --hard` bringt euch jederzeit auf
> den Ausgangsstand zurück.

Dann **`UEBUNG.md`** — sie führt mit fertigen Prompts durch alle sechs Phasen
am Beispiel „Buchung anlegen".

### Voraussetzungen

- **Java 21** und **Maven**
- **Quarkus 3.20.6** im lokalen `~/.m2` — dieselbe Version, die das
  Aufwärm-Projekt aus dem Teilnehmer-Setup zieht. Der erste `mvn test`
  läuft damit **ohne Netz**. Weicht die Version ab, lädt jeder Rechner
  eine komplette Plattform herunter.

**Jede Person arbeitet in ihrem eigenen Klon.** Es gibt keinen gemeinsamen
Zweig, auf dem sich zwölf Leute treffen -- gepusht wird nicht.

## Die Frage, auf die alles zuläuft

Sechs Phasen auf einem Projekt mit drei Klassen sind **Overhead** — und genau
das gehört ausgesprochen. Am Ende der Übung steht deshalb:

> Welches Gate hat sich hier bezahlt gemacht, und welches war Zeremonie?

Das Vorbild ist für ein Produkt mit Geldflüssen, mehreren Mandanten und
Datenschutzauflagen gebaut; dort trägt jedes Gate. Hier trägt vielleicht die Hälfte. Wer das
**spürt**, baut später keinen 23-Schritte-Ablauf für ein Werkzeug mit zwei
Nutzern.
