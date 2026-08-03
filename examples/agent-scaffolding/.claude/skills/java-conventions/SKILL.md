---
name: java-conventions
description: Kennt die Java-Konventionen dieses Repositories -- Paketaufbau, Namensschemata und die Regel zu Geldbetraegen. Gilt fuer Arbeiten an Java-Dateien.
user-invocable: false
paths:
  - "src/**/*.java"
---

# Java-Konventionen in diesem Repository

Das ist Hintergrundwissen, keine Aufgabe. Es gilt fuer jede Aenderung an einer
Java-Datei in diesem Projekt.

## Paketaufbau

Alles unter `at.cgs.seminar`. Keine weiteren Unterpakete -- das Projekt ist zu klein
dafuer.

## Namen

- `*Resource` traegt die HTTP-Oberflaeche und enthaelt keine Fachlogik
- `*Service` traegt die Fachlogik und kennt kein `jakarta.ws.rs`
- Fachobjekte ohne Suffix, also `Booking`, nicht `BookingEntity`

## Geldbetraege

Betraege sind `BigDecimal`, niemals `double` oder `float`. Ein Betrag ohne Waehrung
ist unvollstaendig; die Waehrung steht im Feldnamen oder in einem eigenen Feld.

## Logging

Kein `System.out` und kein `System.err` in `src/main`. Logging laeuft ueber einen
Logger des jeweiligen Frameworks.
