# RFCs — der Ablauf in diesem Projekt

Ein **RFC** (Request for Comments) ist ein Spezifikationsdokument: Es beschreibt
das **Was** und das **Warum** einer Änderung, bevor Code entsteht. Es lebt im
Repo und wird mit dem Code committet.

Das ist die vereinfachte Fassung eines Ablaufs, der in einem echten
Produktprojekt läuft. Dort hat er 23 Schritte, hier sechs — dieselbe Idee, weniger Zeremonie.

## Der Ablauf

| # | Phase | Werkzeug | Artefakt | Gate |
|---|-------|----------|----------|------|
| 1 | **Ticket** | — | `tasks/tickets/T-NNN-*.md` | — |
| 2 | **Analyse** | `/rfc new` | `docs/rfcs/NNN-*.md`, Status `Draft` | — |
| 3 | **Review** | `/rfc review` | Review-Notiz im RFC, Status `In Review` | Hook: Notiz mit Datum muss da sein |
| 3a | **Design-Freigabe** | `/rfc freigabe` | gesetzter Haken, Status `In Progress` | **Mensch** entscheidet, Hook prüft den Haken |
| 4 | **Umsetzung** | `/implement` | Code + Test | `mvn -q test` grün |
| 5 | **Closeout** | `/ship` · `/rfc closeout` | Status `Done`, Eintrag in `tasks/lessons.md` | Hook: Closeout-Notiz mit Datum |
| 6 | **Deploy** | `/deploy` | `release/<version>/quarkus-app/` | Das Abgelegte startet **außerhalb** des Projekts |

Phase **3a** trägt einen Buchstaben statt einer eigenen Nummer, weil sie
nachträglich dazugekommen ist — genau wie im Vorbild, wo Schritte `1b`, `2a`,
`3a`, `6a` heißen. Die Nummerierung ist die Unfallgeschichte eines Ablaufs.

## Die Status-Kette

```
Draft  ->  In Review  ->  Accepted  ->  In Progress  ->  Done
```

- **Draft** — wird noch geschrieben. Der Hook schweigt hier absichtlich.
- **In Review** / **Accepted** — braucht eine **Review-Notiz mit Datum**.
- **In Progress** — braucht den **gesetzten Design-Freigabe-Haken mit Datum**.
  Das ist das Gate: davor keine Zeile Code.
- **Done** — braucht eine **Closeout-Notiz mit Datum**.

## Wann überhaupt ein RFC?

| Situation | Artefakt |
|-----------|----------|
| Neues Feature, neuer Endpunkt mit Fachlogik | **Ticket + RFC** |
| Architekturänderung, neue Abhängigkeit | **Ticket + RFC** |
| Bugfix mit klarem Umfang | **nur Ticket** |
| Tippfehler, Doku-Korrektur | **nichts**, einfach committen |

Faustregel: Sobald jemand in sechs Monaten fragen könnte *„warum ist das so?"*,
gehört die Antwort in einen RFC.

## Was der Hook kann — und was nicht

`.claude/hooks/rfc-gate.py` prüft, **dass** ein Review dokumentiert ist. Er
prüft **nicht**, ob es ein gutes Review war. Das Urteil bleibt beim
`architecture-reviewer`-Subagenten und bei euch.

Der Hook **blockt nicht** — er läuft nach dem Schreiben und meldet zurück.
Das ist Absicht: Ein Gate, das im Entwurf nervt, wird abgeschaltet.

## Werkzeug je Phase

| Phase | Werkzeug |
|-------|----------|
| 2, 3, 5 | `/rfc` — anlegen, Status setzen, Review holen, Closeout |
| 4 | `/ship` — testen, gegen den RFC abgleichen, committen |
| 6 | `/deploy` — bauen, Artefakt nach `release/<version>/` |

**Die drei sind bewusst getrennt.** `/ship` committet und pusht nicht;
`/deploy` veröffentlicht und committet nicht. Testen, Sichern und
Veröffentlichen sind drei Entscheidungen, nicht eine — wer sie zusammenlegt,
merkt beim ersten Fehlschlag, welche davon er gar nicht treffen wollte.

## Vorlage

`docs/rfcs/TEMPLATE.md` — oder einfach `/rfc new "Titel"`.
