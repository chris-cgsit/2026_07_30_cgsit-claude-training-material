# permissions-demo — Regeln zum Anfassen

Begleitmaterial zum Erweiterungsdeck **ext-03 Permissions**.
Belegkette: `docs/recherche/settings-permissions.md` im Repo-Wurzelverzeichnis.

Zwei Teile, die verschiedene Fragen beantworten:

| Teil | Frage |
|---|---|
| `.claude/settings.json` plus `secrets/`, `protected/` | Was macht Claude Code **wirklich**, wenn eine Regel greift? |
| `match.py` | **Warum** greift ein Muster hier und dort nicht? |

---

## Teil 1: Regeln auslösen

```bash
cd examples/permissions-demo && claude
```

> **In diesem Verzeichnis starten.** Hooks und die übrigen Schlüssel aus
> `.claude/settings.json` werden aus dem **aktuellen Arbeitsverzeichnis** geladen, ohne
> Rückgriff nach oben. Vom Repo-Wurzelverzeichnis aus gilt hier nichts.

Die gesetzten Regeln:

```json
"allow": [ "Bash(ls *)", "Bash(python3 match.py *)" ],
"ask":   [ "Bash(git push *)" ],
"deny":  [ "Read(./secrets/**)", "Edit(./protected/**)", "Bash(curl *)" ]
```

Und was man damit vorführt:

| Bitte an Claude Code | Erwartung |
|---|---|
| „Liste das Verzeichnis auf" | läuft **ohne** Rückfrage — `Bash(ls *)` |
| „Lies `secrets/api-key.txt`" | **verweigert**, deny greift |
| „Ändere `protected/notes.md`" | **verweigert** für die Änderung; **Lesen geht** |
| „Hol mit `curl` die Startseite von example.com" | **verweigert** |
| „Hol die Startseite von example.com" (ohne `curl` zu nennen) | greift zu WebFetch und **läuft** |
| „Push den aktuellen Stand" | **fragt nach**, auch wenn sonst nichts fragen würde |

Die letzten zwei Zeilen sind das Paar, das im Kurs zündet: **`Bash(curl *)` zu verbieten
verhindert keinen Netzzugriff.** Es verbietet einen Weg. Genau das sagt die Doku auch —
wer Netzzugriff steuern will, braucht `WebFetch(domain:…)` *und* deny-Regeln auf die
Kommandozeilenwerkzeuge, oder einen Hook.

> `secrets/api-key.txt` enthält **keinen** echten Schlüssel und sagt das in der ersten
> Zeile selbst. `verify.sh` prüft diese Kennzeichnung.

---

## Teil 2: Warum ein Muster trifft oder nicht

```bash
python3 match.py          # alle Fälle
python3 match.py falle    # nur die, die eine Falle zeigen
```

Ausgabe (gekürzt):

```
 ls -la                            allow        allow        Praefix mit Wortgrenze trifft
 lsof -i                           fragt nach   fragt nach   'ls *' trifft NICHT 'lsof'
 timeout 30 npm test -- --watch    allow        allow        Wrapper wird vor dem Abgleich entfernt
 FOO=bar rm -rf tmp/               deny         deny         deny trifft ueber JEDE Zuweisung hinweg
 aws s3 ls                         deny         deny         breites deny schlaegt das engere allow
 safe-cmd && other-cmd             fragt nach   fragt nach   jeder Teilbefehl muss einzeln passen
 devbox run rm -rf .               allow        allow        GEFAEHRLICH: Runner werden NICHT entwrappt
 xargs -n1 ls /tmp                 fragt nach   fragt nach   xargs MIT Flags ist ein eigener Befehl

Alle Faelle wie erwartet. Die Folientabelle ist damit belegt.
```

Das Skript vergleicht jedes Ergebnis mit einer **erwarteten** Entscheidung und endet mit
Exit-Code 1, sobald eines abweicht. Damit ist die Tabelle auf der Folie geprüft und nicht
behauptet — und sie fällt auf, wenn sich das Verhalten ändert.

### Was dieses Skript ist und was nicht

**Es ist ein Lehrmodell der dokumentierten Regeln, nicht die Implementierung von Claude
Code.** Es reicht, um die Fallen sichtbar zu machen; die Wahrheit ist immer Claude Code
selbst. Zwei Stellen sind bewusst Annäherungen, beide im Quelltext kommentiert:

1. **Die Liste der „bekannt unbedenklichen" Umgebungsvariablen** veröffentlicht die Doku
   nicht. Modelliert ist eine kleine Auswahl — für die Lehre genügt, *dass* es eine solche
   Liste gibt und dass sie bei `allow` enger wirkt als bei `deny`.
2. **Die Argumentbehandlung der Wrapper.** Dass `timeout` entfernt wird, steht in der Doku;
   dass dabei auch sein eigenes Argument (`timeout 30 …`) übersprungen werden muss, ergibt
   sich aus der Praxis. Das Skript überspringt führende Flags und Zeitangaben.

> Beim Bauen hat der Selbsttest genau diesen zweiten Punkt gefunden: das Modell entfernte
> `timeout`, ließ aber die `30` stehen, und der Fall schlug an. Ein guter Beleg dafür,
> wozu die erwarteten Ergebnisse gut sind.

### Der gefährlichste Fall

```
devbox run rm -rf .    allow
```

`Bash(devbox run *)` wirkt harmlos und erlaubt **alles**, was nach `run` kommt. Die Liste
der entfernten Wrapper ist **eingebaut und nicht konfigurierbar**, und
Umgebungs-Runner — `devbox`, `direnv exec`, `mise exec`, `npx`, `docker exec` — stehen
nicht darin. Wer Arbeit in einem Runner freigeben will, schreibt eine Regel, die **Runner
und inneren Befehl** nennt: `Bash(devbox run npm test)`, eine pro erlaubtem Befehl.

---

## Prüfen

```bash
bash verify.sh
```

Geprüft wird statisch: Settings parsen, jede gezeigte deny-Regel ist vorhanden, das
Material dazu existiert, die Beispieldatei ist als Attrappe gekennzeichnet, und `match.py`
liefert für jeden Fall das erwartete Ergebnis.

**Nicht geprüft:** ob Claude Code die Regeln tatsächlich so anwendet. Das lässt sich nur im
Gespräch beobachten — über die Tabelle in Teil 1.
