---
name: changing-endpoints
description: Fuehrt durch das Anlegen eines neuen HTTP-Endpunkts oder das Aendern eines bestehenden. Zu benutzen bei Arbeiten an einer Resource-Klasse.
---

# Endpunkt anlegen oder aendern

**Schritt 1: Art der Aenderung bestimmen.**

Frage dich zuerst, welcher der beiden Faelle vorliegt. Lies **nur** die Datei des
Falls, der zutrifft:

- **Neuer Endpunkt**, der noch nicht existiert: lies [create.md](create.md)
- **Bestehender Endpunkt** wird geaendert: lies [edit.md](edit.md)

Bist du unsicher, pruefe mit Grep, ob der Pfad in einer `*Resource.java` schon
vorkommt. Kommt er vor, ist es der zweite Fall.

**Schritt 2:** Dem Ablauf der gelesenen Datei folgen.

Die Konventionen des Projekts stehen im Skill `java-conventions`.
