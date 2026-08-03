---
name: implement
description: Setzt eine kleine Änderung an diesem Projekt um und führt sie durch den vollen Ablauf — Vorprüfung, Umsetzung, Unit-Test, Code-Review, Formatierung. Zu benutzen, wenn ein Feature, ein Endpunkt, eine Regel oder eine Korrektur umgesetzt werden soll.
argument-hint: "[was umgesetzt werden soll]"
arguments: aufgabe
allowed-tools: Bash(mvn -o *) Bash(python3 tools/check-conventions.py *) Bash(python3 tools/check-format.py *) Bash(git status *) Bash(git diff *)
---

# Umsetzen mit Gates

Auftrag: **$aufgabe**

Übertrage diese Checkliste in deine Antwort und hake sie ab. Jeder Schritt hat ein
**maschinelles Kriterium** — einen Exit-Code, keine Einschätzung. Ein Schritt, dessen
Kriterium nicht erfüllt ist, wird **wiederholt**, nicht übersprungen.

```
Fortschritt:
- [ ] 1  Vorpruefung   -- Arbeitsbaum sauber, Aufgabe klein genug, Regeln gelesen
- [ ] 2  Test zuerst   -- ein Test beschreibt die Aufgabe und ist ROT
- [ ] 3  Umsetzung     -- ein Schritt, nicht fuenf
- [ ] 4  Unit-Test     -- mvn -o test ist GRUEN
- [ ] 5  Code-Review   -- durch den code-reviewer-Subagenten
- [ ] 6  Formatierung  -- check-format.py ist gruen
- [ ] 7  Abschluss     -- Zusammenfassung, was geaendert wurde und warum
```

---

## Schritt 1 — Vorprüfung

```bash
git status --short
python3 tools/check-conventions.py
```

**Kriterien:**

1. **Der Arbeitsbaum ist sauber** oder die vorhandenen Änderungen gehören zu dieser Aufgabe.
   Fremde Änderungen mit hineinzunehmen macht den Diff unlesbar — melde es und halte an.
2. **Die Aufgabe ist klein genug für einen Schritt.** Braucht sie mehr als eine Datei *und*
   mehr als eine Regel, zerlege sie und sag das, bevor du anfängst.
3. **Du kennst die Regeln des Projekts.** Sie stehen in `CLAUDE.md`; die wichtigste
   ist der Mandant in jeder Abfrage. Schreibe sie hier nicht neu auf.

Meldet das Konventions-Gate schon **vorher** Verstöße, notiere sie. Sie gehören **nicht** in
diese Änderung — nebenbei mitrepariert wird nichts. Ausnahme: die Aufgabe *ist* die Reparatur.

## Schritt 2 — Test zuerst, und er muss rot sein

Schreibe den Test, der die Aufgabe beschreibt, **bevor** du die Umsetzung schreibst.

```bash
mvn -o test
```

**Kriterium:** Der neue Test **schlägt fehl**. Ein Test, der von Anfang an grün ist, prüft
nicht das, was gefordert war — dann ist er falsch, nicht die Aufgabe erledigt.

Notiere die Fehlermeldung. Sie ist der Beweis, dass der Test etwas misst.

## Schritt 3 — Umsetzung

Ein Schritt. Die kleinste Änderung, die den Test grün macht.

- Fachlogik in den `*Service`, Abfragen ins `*Repository`, HTTP in die `*Resource`
- Der Mandant kommt aus `MandantContext` und geht in **jede** Abfrage
- Kein `System.out`, Geld ist `BigDecimal`

Kein Aufräumen in fremden Dateien, keine Umbenennungen „weil es besser passt".

## Schritt 4 — Unit-Test

```bash
mvn -o test
```

**Kriterium:** Exit-Code 0. Alle Tests grün, nicht nur der neue.

Ist ein **anderer** Test rot geworden, ist das der wichtigere Befund: die Änderung hat etwas
gebrochen. Zurück zu Schritt 3.

## Schritt 5 — Code-Review durch einen anderen

Nicht selbst gegenlesen. Beauftrage den Subagenten:

> Nimm den `code-reviewer` und lass ihn die Änderung dieser Aufgabe prüfen.

**Warum ein anderer:** Wer den Code geschrieben hat, liest über dieselben Stellen hinweg.
Der `code-reviewer` startet mit frischem Kontextfenster, kennt die Projektregeln über
CLAUDE.md und hat ein Gedächtnis über frühere Befunde.

**Kriterium:** Kein Befund der Schwere *kritisch* bleibt offen. Für jeden Befund gilt
entweder: behoben, oder mit einem Satz begründet abgelehnt. Stillschweigend übergehen ist
kein Ergebnis.

Nach einer Behebung: **zurück zu Schritt 4**. Eine Reparatur ohne erneuten Testlauf ist
unbelegt.

## Schritt 6 — Formatierung

```bash
python3 tools/check-format.py
python3 tools/check-format.py --fix    # nur wenn Schritt davor Verstoesse meldet
python3 tools/check-format.py          # Gegenprobe
```

**Kriterium:** Exit-Code 0.

`--fix` behebt Tabulatoren, Leerzeichen am Zeilenende, doppelte Leerzeilen und fehlende
Schlusszeilen. **Zeilenlängen behebt es nicht** — wo umgebrochen wird, ist eine inhaltliche
Entscheidung, die du triffst.

**Erwarte also nicht, dass `--fix` allein Exit 0 herstellt.** Bleiben Zeilenlängen übrig,
brichst du sie selbst um: an einem Argumentkomma, mit einer Einrückung von acht Leerzeichen.
Danach der Prüfer erneut.

Der Bestand ist beim Anlegen des Projekts einmal aufgeräumt worden, das Gate startet also
grün. Wird es rot, hat **deine** Änderung es rot gemacht.

Nach dem Formatieren noch einmal `mvn -o test`. Formatierung sollte nichts brechen; „sollte"
ist kein Kriterium.

## Schritt 7 — Abschluss

Melde in dieser Reihenfolge:

1. **Was geändert wurde** — Dateien und in einem Satz je Datei warum
2. **Der Test**, der die Aufgabe beschreibt, und seine Fehlermeldung aus Schritt 2
3. **Die Review-Befunde** und was mit jedem passiert ist
4. **Wie viele Durchläufe** die Schritte 4 bis 6 gebraucht haben
5. **Was offen bleibt** — notierte Fremdverstöße aus Schritt 1, abgelehnte Befunde

**Nicht committen.** Der Commit ist eine menschliche Entscheidung; dieser Ablauf endet mit
einem prüfbaren Arbeitsbaum, nicht mit Geschichte.

---

## Warum der Ablauf so aussieht

Drei Stellen sind bewusst unbequem, und sie sind der ganze Zweck:

**Der Test muss vorher rot sein.** Sonst weiß niemand, ob er etwas misst. Das ist der
Unterschied zwischen einem Test und einer Zeile, die zufällig grün ist.

**Das Review macht ein anderer.** Ein Subagent mit eigenem Kontextfenster liest den Diff
ohne die Erinnerung daran, warum es beim Schreiben sinnvoll schien.

**Jeder Schritt endet mit einem Exit-Code.** „Sieht gut aus" ist kein Gate. Ein Gate ist
etwas, das Nein sagen kann, ohne müde zu werden.
