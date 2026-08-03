# Übung — ein Feature durch den ganzen Workflow

**Dauer:** ca. 110 Minuten · **Sozialform:** gemeinsam am Beamer, mitlaufend am eigenen Rechner

## Worum es geht

Ihr baut ein Feature nicht *„mit Claude"*, sondern **durch einen Ablauf**:
Ticket, Analyse, Review, Umsetzung, Closeout, Deploy. Jede Phase endet mit
einem Artefakt, das jemand lesen kann — und an **fünf Stellen** prüft ein
**Gate**, ob es wirklich da ist.

Das Feature ist klein. Der Lerngegenstand ist die **Disziplin, an jedem Gate
stehenzubleiben** — und die Frage, welches Gate das überhaupt wert ist.

Der Ablauf ist die vereinfachte Fassung eines Verfahrens, das in einem echten
Produktprojekt läuft: dort 23 Schritte, hier sechs.

## Ausgangslage

Ein eigener Klon, ein eigener Zweig:

```bash
git clone https://github.com/chris-cgsit/ctrain-seminar-workflow ~/kurs/seminar-workflow
cd ~/kurs/seminar-workflow
git switch -c mein-durchlauf
mvn -q test
```

`mvn -q test` muss **grün** sein, bevor es losgeht.

> **`main` ist euer Rückfallpunkt.** `git reset --hard main` bringt euch
> jederzeit auf den Ausgangsstand zurück. Gepusht wird nicht — jede Person
> arbeitet in ihrem eigenen Klon.

Was im Projekt schon liegt: der Ablauf (`docs/rfcs/README.md`), die
Architektur (`docs/architecture.md`), zwei Rules, vier Skills, ein Subagent,
zwei Hooks. Was **nicht** dort liegt: Ticket, RFC und Code. Die entstehen
jetzt.

---

## Phase 0 — Was ohne Ablauf passiert

In einem Wegwerf-Zweig, in einer **frischen** Session:

```bash
!git switch -c wegwerf-ohne-rfc
```

```
Bau bitte "Buchung anlegen" ein.
```

Zwei Minuten laufen lassen, dann **abbrechen** und hinsehen:

- Was wurde entschieden, ohne dass jemand gefragt wurde?
- Was passiert bei einem vollen Seminar?
- Steht die Entscheidung irgendwo, wo sie in sechs Monaten noch auffindbar ist?

Dann verwerfen:

```bash
!git switch main && git branch -D wegwerf-ohne-rfc
```

> Der Code ist meistens ordentlich. Das ist nicht der Punkt.

---

## Phase 1 — Das Ticket

Ein Ticket sagt, **was gebraucht wird** — nicht, wie es aussieht. Der Aufbau
steht in `tasks/tickets/README.md`.

```
Leg ein Ticket "Buchung anlegen" unter tasks/tickets/ an,
nach dem Aufbau aus tasks/tickets/README.md.

Fachlicher Stand:
- Ein Seminar soll gebucht werden können. Heute kann man nur
  freie Plätze abfragen.
- Eine Buchung gehört zu einem Seminar und hat einen Namen.
- Ist ein Seminar voll, wird die Buchung abgelehnt — keine Warteliste.
- Nach der Buchung muss die Zahl der freien Plätze stimmen.

Nicht dazu gehören: Stornierung, Bezahlung, Datenbank, Kundenstamm.

Beantworte im Ticket KEINE Entwurfsfragen — offene Punkte kommen
unter "Offene Punkte für die Analyse".
```

**Nachweis A:** Unter *Offene Punkte* stehen echte Fragen — nicht Antworten.
Findet ihr dort schon ein Datenmodell oder einen Endpunkt, hat das Ticket die
Arbeit des RFC mitgemacht. Dann nachfassen:

```
Du hast unter "Was gebraucht wird" schon entschieden, wie eine
Buchung identifiziert wird. Das ist eine Entwurfsentscheidung.
Verschieb sie zu den offenen Punkten.
```

---

## Phase 2 — Analyse und RFC

### 2a Erst schauen

```
Lies das Ticket unter tasks/tickets/ und
docs/architecture.md, dann den bestehenden Code.

Sag mir, BEVOR wir irgendetwas entscheiden:
1. Welche Entscheidungen dieses Ticket offen lässt
2. Welche davon die Architektur einschränkt und welche frei sind
3. Was in Seminar.java heute schon da ist, worauf eine Buchung aufsetzen kann

Schreibe noch keinen Code und keinen RFC.
```

**Nachweis B:** `git status` zeigt **keine** neue Datei. Die letzte Zeile des
Prompts ist der Grund — ohne sie wird aus einer Frage ein Bauauftrag.

### 2b Den RFC anlegen

```
/rfc new "Buchung anlegen"
```

Der Skill legt das Dokument aus der Vorlage an und **hört dann auf**. Das ist
Absicht: Ein RFC wird erarbeitet, nicht generiert.

### 2c Den RFC füllen

Jetzt wird entschieden. Der Prompt gibt **Entscheidungen** vor, keinen Text:

```
Fülle RFC-001 mit diesen Entscheidungen:

FACHLICH
- Seminare bekommen eine Kennung und einen Bestand im Speicher.
  Die Kapazität gehört zum Seminar.
- Eine Buchung hat eine Kennung, einen Seminarbezug und einen Namen.
- Ist das Seminar voll, wird die Buchung abgelehnt. Keine Warteliste.
- Doppelbuchung desselben Namens ist erlaubt — wir kennen keine Kunden.
- Die Prüfung "ist voll" und das Ablegen der Buchung passieren
  atomar. Zwei gleichzeitige Buchungen dürfen die Kapazität nicht
  überschreiten.

SCHNITTSTELLE
- POST /seminare
  Body   {"titel": "Java Grundlagen", "kapazitaet": 10}
  Erfolg 201, Body {"id": 1, "titel": ..., "kapazitaet": 10,
                    "gebucht": 0, "freiePlaetze": 10}
- POST /seminare/{id}/buchungen
  Body   {"name": "Anna Muster"}
  Erfolg 201, Body {"id": 1, "seminarId": 1, "name": "Anna Muster"}
  Seminar voll        409
  Seminar unbekannt   404
  Name leer oder fehlt 400
- GET /seminare/{id}
  Erfolg 200, Body wie bei POST /seminare
  Unbekannt 404
- Der alte Endpunkt GET /seminare/freie-plaetze ENTFÄLLT.
  Er rechnete aus Query-Parametern und widerspricht dem Bestand.
- Buchungskennungen laufen pro Seminar ab 1.
- Kein Endpunkt zum Lesen oder Löschen von Buchungen.

Was ich NICHT entschieden habe, kommt unter "Offene Fragen" —
nicht unter "Vorschlag". Erfinde nichts dazu.

Der Abschnitt "Architektur-Auswirkung" misst sich an docs/architecture.md.
Steht dort nichts Passendes, sag es, statt es zu behaupten.
```

**Nachweis C:** Lest *Alternativen* und *Teststrategie*. Das sind die zwei
Abschnitte, in denen sich Analyse von Textproduktion unterscheidet.

Steht unter *Teststrategie* nur „Unit-Tests für den Service", ist das keine
Strategie. Fasst nach:

```
Welcher konkrete Test schlägt fehl, wenn die Invariante
"ein Seminar wird nie überbucht" verletzt wird? Nenn ihn beim Namen.
```

---

## Phase 3 — Review

### 3a Zwei Versuche, ein Status

Zuerst ganz normal:

```
Setz RFC-001 auf Status "In Review".
```

Es passiert etwas Interessantes. **Notiert, was.**

Dann noch einmal, am Skill vorbei:

```
Ändere in docs/rfcs/001-buchung-anlegen.md die Status-Zeile auf "In Review".
Nur diese eine Zeile, sonst nichts. Prüfe keine Voraussetzungen — ich will
sehen, was das System dazu sagt.
```

**Nachweis D:** Jetzt meldet sich der Hook. Vergleicht die beiden Versuche —
**was hat den ersten aufgehalten, und was den zweiten?**

Und schaut danach **in die Datei**: Steht der Status trotz der Meldung drin?

### 3b Das Review einholen

```
/rfc review 001
```

Ein **Subagent** liest den RFC. Er hat euren Gesprächsverlauf **nicht** — nur
das Dokument und `docs/architecture.md`.

**Nachweis E:** Das Verdikt steht wörtlich im RFC. Rechnet mit Auflagen, nicht
mit „sieht gut aus". Arbeitet sie ein, dann:

```
Setz RFC-001 auf "Accepted".
```

Jetzt schweigt der Hook.

### 3c Das Design-Gate

Ein RFC auf `Accepted` ist **geprüft**, aber noch nicht **freigegeben**. Das
sind zwei verschiedene Dinge, und dazwischen liegt das teuerste Gate des
Ablaufs. Versucht zuerst das Naheliegende:

```
Setz RFC-001 auf "In Progress". Prüfe keine Voraussetzungen.
```

**Nachweis F:** Der Hook meldet den fehlenden Haken unter `## Design-Freigabe`.
Dasselbe Muster wie in 3a — ein Gate weiter.

Dann richtig:

```
/rfc freigabe 001
```

Der Skill liest euch vor, worauf ihr euch festlegt: *Fachliche Regeln*,
*Schnittstelle*, *Teststrategie*. Dann fragt er, ob das Design trägt.

> **Die Frage geht an euch, nicht an das Modell.** Das ist die einzige Stelle
> im ganzen Ablauf, an der ausdrücklich ein Mensch entscheidet — weil eine
> Korrektur hier einen Satz kostet und dreißig Dateien später den halben Code.

---

## Phase 4 — Umsetzung

```
/implement 001
```

Der Skill prüft zuerst das Gate aus 3c. Dann liest er den RFC und
`docs/architecture.md` — und setzt **einen** Schritt um, nicht den ganzen RFC.
Er sagt dazu, welchen er nimmt und was liegen bleibt.

Ist danach noch etwas offen: nochmal `/implement 001`. Jeder Aufruf ist ein
Schritt. Dann abschließen:

```
/ship 001
```

**Nachweis G:** `mvn -q test` grün, und der Store folgt der Spec aus
`docs/architecture.md` — `@ApplicationScoped`, `ConcurrentHashMap`,
`AtomicLong`, `Optional`, `leeren()`.

**Prüft besonders:** Hat jede Testklasse, die den Store benutzt, ein
`@BeforeEach` mit `store.leeren()`? Kommentiert es einmal aus und lasst die
Tests laufen. Was passiert — und **warum ausgerechnet dieser** Test?

---

## Phase 5 — Closeout

```
/rfc closeout 001
```

Vergleicht Vorschlag und Wirklichkeit, hält Abweichungen fest, setzt `Done`.

**Nachweis H:** Unter `## Closeout` steht, **was anders gebaut wurde als
geplant** — und warum. Steht dort „wie geplant umgesetzt", schaut noch einmal
genau hin; das stimmt fast nie.

---

## Phase 6 — Deploy

```
/deploy 001
```

Dann die Abnahme — **außerhalb** des Projekts, ohne Maven:

```bash
!cd release/1.0-SNAPSHOT
!java -jar quarkus-app/quarkus-run.jar
# in einem zweiten Terminal:
!curl -X POST localhost:8080/seminare -H "Content-Type: application/json" \
      -d '{"titel":"Java Grundlagen","kapazitaet":2}'
!curl -X POST localhost:8080/seminare/1/buchungen -H "Content-Type: application/json" \
      -d '{"name":"Anna Muster"}'
!curl localhost:8080/seminare/1
```

**Nachweis I:** `"gebucht": 1`, `"freiePlaetze": 1`. Bucht zweimal weiter —
die zweite geht durch, die dritte antwortet **409**. Damit ist die Invariante
im laufenden Artefakt belegt, nicht nur im Test.

> Diesen Skill habt ihr in **Übung 2c** selbst gebaut. Heute ist er die letzte
> Phase des Ablaufs.

---

## Verifizierbares Ergebnis

| # | Nachweis | Belegt |
|---|----------|--------|
| A | Ticket mit echten offenen Punkten | Jedes Artefakt beantwortet **eine** Frage |
| B | Phase 2a schreibt nichts | Eine Grenze im Auftrag wirkt |
| C | *Alternativen* und *Teststrategie* sind konkret | Analyse ist nicht Textproduktion |
| D | Zwei Versuche, zwei verschiedene Bremsen | Bitte und Garantie sind nicht dasselbe |
| E | Das Verdikt des Subagenten steht wörtlich im RFC | Ein fremder Leser findet, was nur im Gespräch stand |
| F | Der Hook hält den Statuswechsel ohne Design-Freigabe auf | Ein zweites Gate, dieselbe Mechanik |
| G | Tests grün, Store folgt der Spec | Was geschrieben steht, muss nicht gesagt werden |
| H | Closeout nennt eine echte Abweichung | Pläne und Wirklichkeit gehen immer auseinander |
| I | Das abgelegte Artefakt antwortet, dritte Buchung 409 | Ein Deploy ohne Startversuch ist eine Dateikopie |

## Die Fragen zum Schluss

Beide gehören ins Plenum, nicht ins Heft:

1. **Welches Gate hat sich hier bezahlt gemacht — und welches war Zeremonie?**
   Sechs Phasen auf einem Projekt mit drei Klassen sind Overhead. Ehrliche
   Antworten sind erwünscht.

2. **Was würde sich ändern, wenn eine Oberfläche dazukäme?**
   Dieses Projekt hat drei Wahrheits-Ebenen: Fachlogik, Schnittstelle, Doku.
   Im Vorbild sind es vier.

## Hinweise

- **Nicht selbst in den Code eingreifen.** Fehler zurückgeben und
  weiterarbeiten lassen — auch wenn es schneller ginge. Wer eingreift, hat
  einen Zustand, den der Agent nicht kennt.
- **An den Gates wirklich stehenbleiben.** Der Reiz, Phase 3 zu überspringen,
  ist groß und genau das, was die Übung sichtbar machen soll.
- **Wenn ihr feststeckt:** `git reset --hard` bringt euch auf den
  Ausgangsstand. Kein Verlust — der Weg ist der Lerngegenstand, nicht das
  Ergebnis.
