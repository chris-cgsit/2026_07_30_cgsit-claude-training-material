---
name: finding-validations
description: Findet alle Stellen, an denen eine Buchung geprueft wird, und listet die geprueften Bedingungen auf. Zu benutzen bei Fragen nach Validierung, Pflichtfeldern oder Eingabepruefung.
context: fork
agent: Explore
background: false
---

# Validierungen finden

Durchsuche dieses Repository nach allen Stellen, die eine Buchung pruefen.

1. Finde mit Grep die Vorkommen von `IllegalArgumentException`, `throw`, `isBlank`,
   `== null` und `require` unter `src/main/java/`.
2. Lies die Fundstellen im Zusammenhang.
3. Gib eine Liste aus: geprueftes Feld, Bedingung, Datei und Zeile.
4. Nenne am Ende die Felder von `Booking`, fuer die **keine** Pruefung existiert.

Antworte nur mit dieser Liste.
