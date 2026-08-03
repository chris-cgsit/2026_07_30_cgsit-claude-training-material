---
name: implement
description: Setzt EINEN Schritt aus einem freigegebenen RFC um — Code und Test zusammen. Use when the user wants to start implementing an RFC or continue building it.
user-invocable: true
disable-model-invocation: false
allowed-tools: Read, Write, Edit, Glob, Grep, Bash(mvn *), Bash(ls *)
argument-hint: [NNN]
---

# Umsetzen: ein Schritt aus dem RFC

Phase 4 des Ablaufs aus `docs/rfcs/README.md`. Das Argument ist die RFC-Nummer.

## Help (no-op)

Ist das Argument `help`, `-h` oder `--help`: **nur diese Nutzung ausgeben und STOPPEN.**

> **Nutzung:** `/implement NNN` — setzt **einen** Schritt aus RFC-NNN um, Code und
> Test zusammen. Ohne gesetztes Design-Gate passiert nichts.

## Vorbedingung: das Design-Gate

`docs/rfcs/NNN-*.md` lesen und **beides** prüfen:

1. Status ist `In Progress`.
2. Unter `## Design-Freigabe` steht ein gesetzter Haken mit einem echten Datum.

Fehlt eines davon: **hier aufhören.** Nicht anfangen, nicht „schon mal
vorbereiten", keine Datei anlegen. Melden, was fehlt, und `/rfc freigabe NNN`
anbieten.

Das ist der teuerste Punkt des ganzen Ablaufs: Vor der Freigabe kostet eine
Designkorrektur einen Satz, danach kostet sie den halben Code.

## Vor dem Schreiben lesen

Nicht raten, was im Projekt gilt — es steht geschrieben:

1. **Den RFC**, und zwar die drei Abschnitte, die die Umsetzung binden:
   *Fachliche Regeln* (die Invarianten), *Schnittstelle* (Endpunkte, Formate,
   Statuscodes), *Teststrategie* (welcher Test welche Invariante belegt).
2. **`docs/architecture.md`** — Ablage, Benennung, Persistenzregeln. Die
   Rules unter `.claude/rules/` laden bei den passenden Dateien ohnehin dazu;
   die Architektur-Entscheidungen dahinter stehen aber im Dokument.

Widerspricht der RFC der Architektur, ist das **ein Befund, keine
Ermessensfrage**: melden und nachfragen. Nicht stillschweigend das eine dem
anderen anpassen.

## Umsetzen

1. **Einen Schritt, nicht den ganzen RFC.** Wenn der RFC mehrere Endpunkte
   oder Regeln nennt: den ersten nehmen, der für sich prüfbar ist. Sag
   ausdrücklich, welchen du nimmst und was liegen bleibt.
2. **Code und Test zusammen** — im selben Durchgang, nicht „Tests danach".
   Der Test belegt eine Invariante aus dem RFC; er prüft nicht, dass die
   Methode existiert.
3. **Vertikal schneiden.** Ein Anwendungsfall durch alle Schichten
   (Resource, Fachlogik, Speicher) schlägt „erst alle Klassen, dann alle Tests".
4. **Die einfachste Lösung, die den Test grün macht.** Keine Muster auf
   Vorrat, keine Abstraktion ohne zweiten Fall — so steht es in
   `docs/architecture.md`.
5. `mvn -q test` laufen lassen. Rot: reparieren, nicht weiterbauen.

## Danach

Melden: welcher Schritt umgesetzt ist, welche Tests ihn belegen, was vom RFC
noch offen ist. Dann auf `/ship NNN` hinweisen — Abgleich gegen den RFC und
Commit sind ein eigener Schritt.

Ist noch etwas offen: `/implement NNN` erneut. Jeder Aufruf ist ein Schritt.

## Was dieser Skill nicht tut

- **Er committet nicht.** Das ist `/ship`.
- **Er ändert den RFC nicht.** Fällt bei der Umsetzung etwas auf, das im RFC
  falsch steht, ist das eine Rückmeldung an den Menschen — der RFC wird nicht
  passend zum Code umgeschrieben. Genau das wäre die Zeremonie-Falle: ein
  Dokument, das nachträglich recht bekommt.
- **Er setzt kein Gate.** Wenn die Freigabe fehlt, ist das das Ergebnis,
  kein Hindernis.
