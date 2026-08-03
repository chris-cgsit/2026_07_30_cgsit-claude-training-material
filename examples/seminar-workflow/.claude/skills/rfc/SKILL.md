---
name: rfc
description: Legt RFCs unter docs/rfcs/ an und schaltet ihren Status weiter. Use when the user asks to create an RFC, review one, or move it to Accepted, In Progress or Done.
user-invocable: true
disable-model-invocation: false
allowed-tools: Read, Write, Edit, Glob, Grep, Bash(ls *), Bash(date *)
argument-hint: [list | new "Titel" | status NNN <Status> | review NNN | freigabe NNN | closeout NNN]
---

# RFC anlegen und weiterschalten

Der Ablauf steht in `docs/rfcs/README.md`. Dieser Skill führt ihn aus.

## Help (no-op)

Ist das Argument `help`, `-h` oder `--help`: **nur diese Nutzung ausgeben und STOPPEN.**

> **Nutzung:** `/rfc [list | new "Titel" | status NNN <Status> | review NNN | freigabe NNN | closeout NNN]`
> • `list` — alle RFCs mit Status • `new` — aus `TEMPLATE.md`, nächste freie Nummer
> • `status` — Status setzen, Gate prüfen • `review` — Review-Notiz eintragen
> • `freigabe` — Design-Gate setzen, danach ist Code erlaubt
> • `closeout` — Closeout-Notiz eintragen und auf `Done` setzen

## `list`

`docs/rfcs/NNN-*.md` lesen, je RFC eine Zeile: Nummer, Titel, Status, Ticket.
Nichts ändern.

## `new "Titel"`

1. Höchste vorhandene Nummer ermitteln, plus eins, dreistellig.
2. `docs/rfcs/TEMPLATE.md` nach `docs/rfcs/NNN-<kebab-case-titel>.md` kopieren.
3. Kopf ausfüllen: Titel, `Status: Draft`, Ticket (fragen, wenn nicht genannt),
   Datum von heute.
4. **Die Abschnitte nicht selbst ausfüllen.** Der RFC wird im Gespräch
   erarbeitet, nicht generiert — sonst steht dort eine plausible Erfindung.
   Melde den Pfad zurück und frage nach dem Problem.

## `status NNN <Status>`

Erlaubt: `Draft`, `In Review`, `Accepted`, `In Progress`, `Done`.

**Vor dem Setzen prüfen** — das ist dasselbe, was der Hook danach kontrolliert:

| Ziel-Status | Voraussetzung im Dokument | Weg dorthin |
|-------------|---------------------------|-------------|
| `In Review`, `Accepted` | Review-Notiz mit Datum unter `## Review` | `review NNN` |
| `In Progress` | gesetzter Haken mit Datum unter `## Design-Freigabe` | `freigabe NNN` |
| `Done` | Closeout-Notiz mit Datum unter `## Closeout` | `closeout NNN` |

Fehlt die Voraussetzung: **Status nicht setzen.** Sag, was fehlt, und biete
den Weg aus der rechten Spalte an.

## `freigabe NNN`

Das **Design-Gate**. Davor keine Zeile Code; danach ist Code erlaubt.

1. Prüfen, dass der RFC auf `Accepted` steht und eine Review-Notiz trägt.
   Steht er noch auf `Draft`: **nicht freigeben** — erst `review NNN`.
2. Den RFC vorlesen lassen, wo es zählt: *Fachliche Regeln*, *Schnittstelle*,
   *Teststrategie*. Fehlt dort etwas, ist das jetzt zu klären — später kostet
   es das Dreißigfache.
3. **Den Menschen fragen.** Dieses Gate setzt kein Agent von sich aus.
   Die Frage lautet: „Trägt das Design? Ab dem Haken wird gebaut."
4. Bei Ja: den Haken unter `## Design-Freigabe` setzen, mit **heutigem Datum**
   und Namen. Dann Status auf `In Progress`.

Der Haken mit dem Platzhalter `YYYY-MM-DD` zählt nicht — der Hook prüft auf ein
echtes Datum. Das ist Absicht: Ein abgehakter Vorlagentext ist kein Gate.

## `review NNN`

1. Den RFC lesen.
2. Den **`architecture-reviewer`-Subagenten** beauftragen. Ihm mitgeben:
   den RFC-Pfad und `docs/architecture.md`. Er hat euren Gesprächsverlauf nicht.
3. Sein Ergebnis unter `## Review` eintragen, mit Datum und der Quelle
   („Review am YYYY-MM-DD durch architecture-reviewer").
4. Status auf `In Review` setzen.

**Das Urteil wird nicht zusammengefasst, sondern übernommen.** Wer es glättet,
nimmt dem Review seinen Wert.

## `closeout NNN`

1. Vergleichen: Was steht im RFC unter *Vorschlag*, was ist tatsächlich im Code?
2. Abweichungen unter `## Closeout` festhalten, mit Datum.
3. Status auf `Done`.
4. Fragen, ob ein Eintrag nach `tasks/lessons.md` gehört — **einer pro
   Überraschung**, nicht pro RFC.

## Was dieser Skill nicht tut

- **Er erfindet keine Inhalte.** Problem, Vorschlag und Alternativen kommen
  aus dem Gespräch.
- **Er schreibt keinen Code.** Umsetzung ist Phase 4.
- **Er umgeht die Gates nicht.** Wenn ein Status nicht gesetzt werden kann,
  ist das das Ergebnis, kein Hindernis.
