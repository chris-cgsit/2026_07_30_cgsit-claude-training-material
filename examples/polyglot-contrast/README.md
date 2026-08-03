# polyglot-contrast — schedule-check

Kleines Python-CLI, das einen Kursplan auf **Raum- und Terminkonflikte** prüft.

Im Kurs dient es der Exploration-Demo: eine fremde Codebasis in einer anderen Sprache,
die niemand im Raum vorher gesehen hat — inklusive Trainer:in.

## Ausführen

Voraussetzung: **Python 3.10+**. Keine Abhängigkeiten, kein `pip install`, kein Internet.

```bash
python3 main.py beispiel.json
python3 main.py beispiel.json --format json
python3 main.py beispiel.json --only room-double-booking
python3 main.py --list-rules
```

Exit-Code: `0` ohne Fehler, `1` bei Konflikten, `2` bei unbrauchbarer Eingabe.
Mit `--strict` zählen auch Warnungen als Fehler.

## Eingabeformat

Eine JSON-Datei mit `rooms` und `sessions`, siehe `beispiel.json`.
Ein Raum hat Name, Kapazität, Öffnungszeiten und Ausstattung; eine Einheit hat Tag,
Uhrzeit, Raum, Trainer:in, Teilnehmerzahl und optional benötigte Ausstattung.

## Geprüfte Regeln

| Regel                    | Schwere  | Bedeutung                                     |
|--------------------------|----------|-----------------------------------------------|
| `unknown-room`           | Fehler   | Einheit verweist auf einen unbekannten Raum   |
| `room-double-booking`    | Fehler   | zwei Einheiten überlappen im selben Raum      |
| `trainer-double-booking` | Fehler   | Trainer:in ist gleichzeitig doppelt verplant  |
| `capacity-exceeded`      | Fehler   | mehr Teilnehmer:innen als Sitzplätze          |
| `outside-opening-hours`  | Fehler   | Einheit liegt außerhalb der Raumöffnungszeit  |
| `missing-equipment`      | Warnung  | benötigte Ausstattung fehlt im Raum           |
| `tight-turnaround`       | Warnung  | unter 15 Minuten Pause zwischen zwei Einheiten|

Die Beispieldatei enthält absichtlich Konflikte aller Art.

## Dateien

```
main.py        CLI, Argumente, Exit-Codes
model.py       Datenmodell und JSON-Laden
rules.py       die Prüfregeln
report.py      Text- und JSON-Ausgabe
beispiel.json  Beispielplan mit Konflikten
```
