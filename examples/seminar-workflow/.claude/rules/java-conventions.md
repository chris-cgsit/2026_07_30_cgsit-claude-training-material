---
description: Java-Konventionen in diesem Projekt
paths: "**/*.java"
---

- Tests immer mit `mvn -q test` starten, nie ein einzelnes Modul.
- Dateiablage und Benennung: siehe `docs/architecture.md`.
- Keine Zusammenfassung am Ende der Antwort.
- Keine neue Abhängigkeit ohne Rückfrage.
- KISS: die einfachste Lösung, die den Test grün macht. Keine Muster auf
  Vorrat, keine Abstraktion ohne zweiten Fall.
