---
name: java-conventions
description: Kennt die Konventionen dieses Projekts -- Mandant in jeder Abfrage, Geld als BigDecimal, kein System.out, Schichtentrennung. Gilt fuer Arbeiten an Java-Dateien.
user-invocable: false
paths:
  - "src/**/*.java"
---

# Konventionen dieses Projekts

Hintergrundwissen, keine Aufgabe. Gilt fuer jede Aenderung an einer Java-Datei.

## Die drei geprueften Regeln

1. **Der Mandant gehoert in JEDE Abfrage.** Er kommt aus `MandantContext`
   (Header `X-Mandant`, Vorgabe `cgs`). Eine Abfrage ohne ihn liefert die Daten eines
   anderen Mandanten. Das ist eine Querschnittsregel -- sie wird beim Erweitern zuerst
   vergessen.
2. **Geld ist `BigDecimal`**, niemals `double` oder `float`.
3. **Kein `System.out` und kein `System.err`** in `src/main`.

Geprueft mit `python3 tools/check-conventions.py`, Exit-Code 1 bei Verstoessen.

## Schichten

- `*Resource` traegt HTTP und enthaelt keine Fachlogik
- `*Service` traegt die Fachlogik und kennt kein `jakarta.ws.rs`
- `*Repository` traegt die Abfragen -- hier gilt Regel 1 besonders
- Fachobjekte ohne Suffix: `Seminar`, nicht `SeminarEntity`

## Bauen

Immer offline: `mvn -o test`. Das Projekt soll ohne Netz durchlaufen.
