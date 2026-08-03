---
name: reviewing-with-template
description: Erstellt einen Review-Bericht zu einer Java-Datei in einem festen Format. Zu benutzen, wenn ein Review, eine Codepruefung oder eine Einschaetzung zu einer Datei gefragt ist.
argument-hint: "[pfad-zur-datei]"
arguments: datei
---

# Review-Bericht

Pruefe `$datei`. Ohne Argument: alle Dateien unter `src/main/java/`.

Benutze **genau** diese Vorlage. Keine zusaetzlichen Abschnitte, keine Einleitung,
kein Schlusswort:

```markdown
# Review: <Dateiname>

## Einschaetzung
<ein Satz>

## Befunde
| Zeile | Schwere | Befund | Vorschlag |
|---|---|---|---|

## Was gut ist
- <ein bis drei Punkte>
```

Erlaubte Werte fuer Schwere: `kritisch`, `warnung`, `hinweis`. Nichts anderes.

Gibt es keine Befunde, bleibt die Tabelle leer und "Einschaetzung" sagt es in
einem Satz.
