---
description: Regeln für die REST-Schnittstelle
paths: "**/api/*Resource.java"
---

- Die Resource rechnet nicht. Sie ruft die Fachlogik auf und formt die
  Antwort — ein dünner Adapter.
- Antwort- und Anfrage-Typen (Records) liegen bei der Resource, nicht im
  Fachpaket. Die Fachlogik kennt kein JSON.
- Nicht gefunden antwortet 404, nie 200 mit leerem Körper.
  Ungültige Eingabe antwortet 400. Verletzte Fachregel antwortet 409.
- Pfade in der Mehrzahl und klein: `/seminare`.
- Kein Stacktrace im Antwortkörper.
- Die Schichtung steht in `docs/architecture.md` — bei Zweifeln dort nachsehen,
  nicht hier raten.
