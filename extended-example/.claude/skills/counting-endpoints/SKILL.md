---
name: counting-endpoints
description: Zaehlt die HTTP-Endpunkte pro Resource-Klasse mit einem mitgelieferten Skript. Zu benutzen, wenn eine Zahl gefragt ist statt einer Aufzaehlung.
allowed-tools: Bash(${CLAUDE_SKILL_DIR}/scripts/count-endpoints.py *)
---

# Endpunkte zaehlen

Fuehre das mitgelieferte Skript aus:

```bash
python3 ${CLAUDE_SKILL_DIR}/scripts/count-endpoints.py src/main/java/at/cgs/training/seminar/api
```

Gib die Ausgabe unveraendert weiter.

Das Skript ist auszufuehren, nicht zu lesen. Es ist verlaesslicher als selbst
geschriebener Zaehlcode und kostet keine Token fuer die Codeerzeugung.
