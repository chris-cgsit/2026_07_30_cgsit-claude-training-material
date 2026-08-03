---
name: ship
description: Baut, testet und committet den aktuellen Stand gegen einen RFC. Use when the user wants to finish or commit an implementation.
user-invocable: true
disable-model-invocation: false
allowed-tools: Read, Grep, Glob, Bash(mvn *), Bash(git *)
argument-hint: [NNN]
---

# Umsetzung abschließen

Phase 4 des Ablaufs aus `docs/rfcs/README.md`. Das Argument ist die RFC-Nummer.

## Help (no-op)

Ist das Argument `help`, `-h` oder `--help`: **nur diese Nutzung ausgeben und STOPPEN.**

> **Nutzung:** `/ship NNN` — Test, Abgleich gegen RFC-NNN, Commit.
> Bricht der Test, wird nichts committet.

## Schritte

1. **Testen:** `mvn -q test`
   Bricht der Test: **hier aufhören.** Nichts committen, Fehlerausgabe
   zurückmelden. Ein roter Stand wird nicht abgeschlossen.

2. **Abgleich gegen den RFC.** `docs/rfcs/NNN-*.md` lesen und Punkt für Punkt
   prüfen:
   - Sind die **fachlichen Regeln** aus dem RFC durch einen Test belegt?
     Nicht „gibt es Tests", sondern: Welcher Test schlägt fehl, wenn die
     Invariante verletzt wird?
   - Stimmt die **Schnittstelle** mit dem überein, was im RFC steht?
   - Ist die **Architektur-Auswirkung** eingetreten wie beschrieben — und
     falls nicht, muss `docs/architecture.md` nach?

   Abweichungen **melden, nicht stillschweigend angleichen.** Eine Abweichung
   ist entweder ein Fehler im Code oder eine Erkenntnis für den RFC; beides
   entscheidet der Mensch.

3. **Committen.** Betreff nennt den RFC:
   `RFC-NNN: <was fachlich passiert ist>`
   Der Rumpf sagt **warum**, nicht welche Zeilen. Kein `Co-Authored-By`.

4. **Danach:** auf `/rfc closeout NNN` hinweisen. Der Commit ist nicht das
   Ende des Ablaufs.

## Was dieser Skill nicht tut

- **Er pusht nicht.** Push ist eine eigene Entscheidung.
- **Er repariert keine Tests, um grün zu werden.** Ein Test, der angepasst
  wird, damit er durchgeht, ist kein Nachweis mehr.
