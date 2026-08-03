---
name: drafting-release-notes
description: Schreibt einen Entwurf fuer RELEASE-NOTES.md aus den Aenderungen im Arbeitsverzeichnis. Nur manuell auszuloesen.
disable-model-invocation: true
argument-hint: "[version]"
arguments: version
---

# Release-Notes entwerfen

Schreibe `RELEASE-NOTES.md` im Wurzelverzeichnis dieses Beispielprojekts. Ueberschreibe
eine vorhandene Datei.

Version: `$version` (ohne Argument: `unreleased`)

Aufbau:

```markdown
# $version

## Geaendert
- <eine Zeile pro fachlicher Aenderung>
```

Nimm die Aenderungen aus `git status --short` und `git diff`. Sind keine Aenderungen
da, schreibe unter "Geaendert" die Zeile `- keine Aenderungen im Arbeitsverzeichnis`.

Dieser Skill hat einen Seiteneffekt: er schreibt eine Datei. Genau deshalb steht
`disable-model-invocation: true` im Frontmatter -- der Zeitpunkt gehoert dem Menschen.
