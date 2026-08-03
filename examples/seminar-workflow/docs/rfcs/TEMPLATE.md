# RFC-NNN: <Titel>

**Status:** Draft
**Ticket:** T-NNN
**Datum:** YYYY-MM-DD

## Problem

Was geht heute nicht, oder was fehlt? **Ohne Lösung** — nur der Zustand und
warum er stört. Wer hier schon die Lösung beschreibt, hat die Alternativen
nie ernsthaft geprüft.

## Vorschlag

Die Lösung in drei bis fünf Sätzen. Das **Was**, nicht das Wie.

## Fachliche Regeln

Die Invarianten, die danach gelten müssen. Prüfbar formuliert —
„ein Seminar wird nie überbucht", nicht „Buchungen werden korrekt behandelt".

## Schnittstelle

Endpunkte, Anfrage- und Antwortformate, Statuscodes. Genau so viel, dass
jemand ohne Rückfrage implementieren kann.

## Architektur-Auswirkung

Was ändert sich an `docs/architecture.md`? Neue Klassen, neue Packages,
neue Abhängigkeiten? **Wenn nichts: „keine" hinschreiben** — das ist eine
Aussage, kein Weglassen.

## Alternativen

Was wurde erwogen und **warum verworfen**? Eine Alternative genügt, aber
sie muss echt sein. „Nichts tun" zählt.

## Teststrategie

Welche Tests belegen, dass es funktioniert? Welcher Test würde fehlschlagen,
wenn die Invariante verletzt wird?

## Offene Fragen

Was ist noch nicht entschieden? Leere Liste ist erlaubt — aber nur, wenn
es stimmt.

---

## Review

> **Pflicht ab Status `In Review`.** Der Hook prüft, dass hier eine Notiz
> mit Datum steht — nicht, ob sie gut ist.

**Review am YYYY-MM-DD durch <wer>:**
Befund in zwei bis drei Sätzen. Was wurde geprüft, was war strittig,
was wurde geändert.

## Design-Freigabe

> **Pflicht ab Status `In Progress`.** Der Haken ist das Gate: davor wird
> keine Zeile Code geschrieben. Hier ist eine Korrektur noch fast gratis —
> in dreißig Dateien ist sie es nicht mehr.

- [ ] Design freigegeben am YYYY-MM-DD durch <wer> — ab hier ist Code erlaubt.

## Closeout

> **Pflicht ab Status `Done`.**

**Closeout am YYYY-MM-DD:**
Was wurde tatsächlich gebaut, wo weicht es vom Vorschlag ab, und warum.
Lessons wandern nach `tasks/lessons.md`.
