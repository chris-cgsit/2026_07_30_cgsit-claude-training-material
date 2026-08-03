---
name: deploy
description: Baut das Projekt und legt das lauffähige Artefakt unter release/<version>/ ab. Use when the user asks to deploy or release.
user-invocable: true
disable-model-invocation: false
allowed-tools: Bash(mvn:*), Bash(cp:*), Bash(rm:*), Bash(mkdir:*), Bash(ls:*), Read
argument-hint: [NNN]
---

# Deploy: bauen und ablegen

Phase 6 des Ablaufs aus `docs/rfcs/README.md` — die letzte. Das optionale
Argument ist die RFC-Nummer, zu der veröffentlicht wird.

Kein Server, kein Netz: Der Ablageort ist ein Ordner im Projekt.

## Help (no-op)

Ist das Argument `help`, `-h` oder `--help`: **nur diese Nutzung ausgeben und STOPPEN.**

> **Nutzung:** `/deploy [NNN]` — baut und legt das Artefakt unter
> `release/<version>/` ab. Bricht der Build, wird nichts kopiert.

## Vorbedingung

Der RFC steht auf `Done`. Wer vorher veröffentlicht, veröffentlicht einen
Stand, den niemand abgenommen hat — **melden und nachfragen**, nicht
stillschweigend fortfahren.

## Schritte

1. **Bauen:** `mvn -q clean package`
   Bricht der Build ab: **hier aufhören.** Nichts löschen, nichts kopieren,
   die Fehlerausgabe zurückmelden. Ein halb gefülltes `release/` ist
   schlimmer als ein leeres.

2. **Version lesen:** die `<version>` aus `pom.xml` — nicht aus dem
   Dateinamen raten, nicht fest eintippen.

3. **Ablage vorbereiten:** `release/<version>/` leeren und neu anlegen.

4. **Artefakt kopieren:** den **ganzen Ordner** `target/quarkus-app/` nach
   `release/<version>/`.

   > Quarkus baut standardmäßig ein **Fast-Jar**. Das Artefakt ist der
   > Ordner, nicht die `quarkus-run.jar` darin — sie enthält keine
   > Abhängigkeiten und startet ohne die Geschwister `app/`, `lib/`,
   > `quarkus/` nicht.

5. **Melden**, was abgelegt wurde: Zielpfad, Version, Startbefehl —
   und, falls ein RFC genannt war, dessen Nummer.

## Abnahme

Der Deploy ist erst fertig, wenn das hier durchläuft — **außerhalb** des
Projektbaums, ohne Maven:

```bash
cd release/1.0-SNAPSHOT
java -jar quarkus-app/quarkus-run.jar
curl "localhost:8080/seminare/freie-plaetze?kapazitaet=10&gebucht=3"
# {"ausgebucht":false,"freiePlaetze":7,"gebucht":3,"kapazitaet":10}
```

**Die Erfolgsmeldung dieses Skills ist keine Abnahme.** Sie sagt nur, dass
die Befehle durchgelaufen sind — nicht, dass dabei etwas Lauffähiges
herauskam. Erst der Startversuch sagt das.

## Was dieser Skill nicht tut

- **Er committet nicht.** Das war `/ship`.
- **Er pusht nicht, und er kennt keinen Server.** `release/` ist ein Ordner.
- **Er repariert den Build nicht, um grün zu werden.**
