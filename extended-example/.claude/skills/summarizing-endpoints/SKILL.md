---
name: summarizing-endpoints
description: Listet die HTTP-Endpunkte dieses Repositories mit Methode, Pfad und Rueckgabetyp auf. Zu benutzen, wenn nach den Endpunkten, der API-Oberflaeche oder den Routen gefragt wird.
---

# Endpunkte zusammenfassen

Lies alle Dateien unter `src/main/java/**/*Resource.java` und gib eine Tabelle aus:

| Methode | Pfad | Rueckgabetyp |
|---|---|---|

Den Pfad aus `@Path` der Klasse und der Methode zusammensetzen. Wenn eine Methode
kein eigenes `@Path` hat, gilt der Klassenpfad.

Nenne am Ende die Anzahl der gefundenen Endpunkte.
