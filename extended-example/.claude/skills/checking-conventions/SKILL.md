---
name: checking-conventions
description: Prueft die Konventionen dieses Projekts und behebt die Verstoesse, bis der Pruefer sauber ist. Zu benutzen bei Aufraeumarbeiten, vor einem Commit, oder wenn nach Konventionen, Regeln oder Code-Qualitaet gefragt wird.
allowed-tools: Bash(python3 tools/check-conventions.py *) Bash(mvn -o *)
---

# Konventionen pruefen und beheben

Uebertrage diese Checkliste in deine Antwort und hake sie ab:

```
Fortschritt:
- [ ] 1  Pruefer laufen lassen (--json)
- [ ] 2  Verstoesse EINZELN beheben
- [ ] 3  Pruefer erneut laufen lassen
- [ ] 4  erst weiter, wenn "exit": 0
- [ ] 5  mvn -o test
```

## Schritt 1 — Pruefer laufen lassen

```bash
python3 tools/check-conventions.py --json
```

**Verarbeite die Ausgabe als Struktur, nicht als Text.** Der Pruefer haelt sich an einen
Vertrag, der in seinem Kopfkommentar steht:

| Feld | Bedeutung |
|---|---|
| `exit` | `0` sauber · `1` Verstoesse · `2` Aufruffehler |
| `geprueft` | Zahl der geprueften Dateien |
| `verstoesse[]` | je Verstoss ein Objekt |
| `verstoesse[].regel` | `mandant` \| `geld` \| `logging` |
| `verstoesse[].datei` | Pfad relativ zu `src/main/java` |
| `verstoesse[].zeile` | Zeilennummer |
| `verstoesse[].gefunden` | die beanstandete Stelle |
| `verstoesse[].erwartet` | was dort stehen soll |

Bei `"exit": 2` ist die Ausgabe **auch** ein gueltiges Objekt, dann mit einem Feld `fehler`
und leerem `verstoesse`. Du musst nie raten, ob du JSON bekommst.

**Bei `"exit": 2`** liegt ein Aufruffehler vor, kein Codefehler: melde `fehler` und halte an.
Nichts beheben.

## Schritt 2 — Verstoesse einzeln beheben

Arbeite `verstoesse[]` der Reihe nach ab. Fuer jeden Eintrag:

1. Oeffne `datei` an `zeile`
2. Vergleiche mit `gefunden`, damit du an der richtigen Stelle bist
3. Setze um, was in `erwartet` steht
4. **Einen** Verstoss pro Durchlauf

Nach `regel` unterscheiden sich die Reparaturen:

- **`mandant`** — der Mandant gehoert in die Abfrage. Meist gibt es schon eine Ueberladung
  mit Mandant; dann ist die Frage, ob die Methode ohne ihn ueberhaupt gebraucht wird.
  **Toter Code wird geloescht, nicht repariert** — pruefe mit Grep, ob sie jemand aufruft,
  und sag, was du vorschlaegst, bevor du loeschst.
- **`geld`** — `BigDecimal` statt `double`, Import ergaenzen, Getter und Setter mitziehen.
- **`logging`** — Logger statt `System.out`, oder die Zeile entfernen, wenn sie nur beim
  Entwickeln geholfen hat.

Die geltenden Regeln stehen in `CLAUDE.md` — schreibe sie hier nicht neu auf.

## Schritt 3 — Pruefer erneut laufen lassen

Dieselbe Zeile wie in Schritt 1.

## Schritt 4 — Abbruchbedingung

Ist `"exit"` noch `1`, zurueck zu Schritt 2. **Erst weitermachen, wenn `"exit": 0` ist.**

## Schritt 5 — Tests

```bash
mvn -o test
```

Eine Reparatur ohne gruenen Testlauf ist unbelegt. Ist ein Test rot geworden, ist das der
wichtigere Befund als die Konvention.

## Abschluss

Melde: wie viele Verstoesse anfangs, wie viele Durchlaeufe, was du geloescht statt repariert
hast, und ob `mvn -o test` gruen ist.
