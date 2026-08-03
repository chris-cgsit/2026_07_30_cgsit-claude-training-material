---
name: checking-conventions
description: Prueft die Java-Konventionen dieses Repositories und behebt die Verstoesse, bis der Pruefer gruen ist. Zu benutzen bei Aufraeumen, Konventionspruefung oder vor einem Commit.
allowed-tools: Bash(${CLAUDE_SKILL_DIR}/scripts/validate-conventions.py *)
---

# Konventionen pruefen und beheben

Uebertrage diese Checkliste in deine Antwort und hake sie ab:

```
Fortschritt:
- [ ] Schritt 1: Pruefer laufen lassen
- [ ] Schritt 2: Verstoesse einzeln beheben
- [ ] Schritt 3: Pruefer erneut laufen lassen
- [ ] Schritt 4: erst weiter, wenn er gruen ist
```

**Schritt 1: Pruefer laufen lassen**

```bash
python3 ${CLAUDE_SKILL_DIR}/scripts/validate-conventions.py src/main/java
```

**Schritt 2: Verstoesse beheben**

Jede Meldung nennt Datei, Zeile und die erwartete Form. Behebe **einen** Verstoss,
dann den naechsten. Die geltenden Regeln stehen im Skill `java-conventions` -- schreibe
sie hier nicht neu auf.

**Schritt 3: Pruefer erneut laufen lassen**

Dieselbe Zeile wie in Schritt 1.

**Schritt 4: Abbruchbedingung**

Meldet der Pruefer noch Verstoesse, zurueck zu Schritt 2. Erst wenn er
`0 Verstoesse` meldet, ist der Auftrag erledigt.

Melde am Ende, wie viele Durchlaeufe der Pruefer gebraucht hat.
