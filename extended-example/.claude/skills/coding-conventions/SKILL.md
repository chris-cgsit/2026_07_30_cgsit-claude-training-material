---
name: coding-conventions
description: Fuehrt durch die Entscheidungen, die beim Schreiben neuen Java-Codes anfallen -- welche Schicht, wie der Mandant durchgereicht wird, welcher Typ fuer Geld. Zu benutzen, BEVOR eine neue Klasse, eine neue Repository-Methode, ein neues Feld oder ein neuer Endpunkt entsteht.
allowed-tools: Read, Grep, Glob, Edit, Write, Bash(python3 tools/check-conventions.py *), Bash(python3 tools/check-format.py *), Bash(mvn -o *)
---

# Konventionen beim Schreiben

Dieses Skill greift **vorher**. Es beantwortet die Fragen, die sich beim Tippen stellen,
damit das Gate am Ende nichts zu melden hat.

Zur Abgrenzung:

| Skill | Zeitpunkt |
|---|---|
| `coding-conventions` (hier) | waehrend eine Zeile entsteht |
| `checking-conventions` | hinterher, behebt Verstoesse bis `exit 0` |
| `java-conventions` | Hintergrundwissen, laedt automatisch bei `src/**/*.java` |

Die drei Regeln selbst stehen in `CLAUDE.md` und in `java-conventions`. Hier stehen sie
nicht noch einmal -- hier steht, **wo im Code sie entschieden werden**.

Uebertrage diese Checkliste in deine Antwort und hake sie ab:

```
Fortschritt:
- [ ] 1  Schicht und Name festlegen
- [ ] 2  Mandant durchziehen -- Service holt, Repository nimmt
- [ ] 3  Geld an jeder Grenze BigDecimal
- [ ] 4  Logger statt Konsole
- [ ] 5  selbst pruefen, was das Gate nicht sieht
- [ ] 6  Gate und Tests
```

## Schritt 1 -- Schicht und Name festlegen

Erst entscheiden, wohin die neue Sache gehoert. Die Verzeichnisse und Suffixe stehen in
`CLAUDE.md`. Zwei Dinge, die man dort nicht sieht:

- Ein `*Service` bekommt seine Abhaengigkeiten **ueber den Konstruktor**, nicht ueber
  `@Inject` am Feld. Vorbild: `SeminarService` in
  `src/main/java/at/cgs/training/seminar/service/SeminarService.java`.
- Schreibende Service-Methoden tragen `@Transactional`, lesende nicht. Vorbild:
  `SeminarService.create(CreateSeminarRequest)`.

Geht es um einen **HTTP-Endpunkt**, ist das Skill `changing-endpoints` zustaendig. Dort
steht der Ablauf; hier nur der Teil, der den Mandanten betrifft (Schritt 2).

## Schritt 2 -- Mandant durchziehen

Der Mandant wird in genau einer Schicht **geholt** und in genau einer **entgegengenommen**.
Dazwischen wird er als Wert weitergegeben, nicht erneut beschafft.

| Schicht | Aufgabe beim Mandanten |
|---|---|
| `*Resource` | **nichts**. Kennt `MandantContext` nicht. `SeminarResource` hat das Feld bewusst nicht. |
| `*Service` | haelt `MandantContext mandant` als Konstruktorfeld und ruft `mandant.current()` |
| `*Repository` | nimmt `String mandant` als **ersten** Parameter und setzt ihn in die Abfrage |

So sieht die Kette im Bestand aus:

```java
// Service: holt den Mandanten
seminarRepository.findByIdForMandant(mandant.current(), id);

// Repository: nimmt ihn als ersten Parameter, und er landet in der Abfrage
public Seminar findByIdForMandant(String mandant, Long id) {
    return find("mandant = ?1 and id = ?2", mandant, id).firstResult();
}
```

Namensmuster fuer neue Repository-Methoden -- entweder Suffix `...ForMandant`
(`listForMandant`, `findByIdForMandant`) oder der Mandant einfach als erster Parameter
(`countForKunde(String mandant, Long kundeId)`).

**Beim Schreiben zwei Fehler zuerst ausschliessen:**

1. Die Methode ist "nur intern" -- trotzdem nimmt sie den Mandanten mit. `CLAUDE.md` sagt
   das ausdruecklich.
2. Der Parameter `mandant` ist da, taucht aber im Abfrage-String nicht auf. Dann ist die
   Methode falsch **und** das Gate schweigt (siehe Schritt 5).

Als Gegenbeispiel dienen die zwei absichtlichen Befunde im Bestand
(`SeminarRepository.listStartingAfter`, `BookingRepository.listForSeminar(Long)`).
**Nicht reparieren** -- sie sind Uebungsmaterial, `verify.sh` prueft, dass sie bleiben.

## Schritt 3 -- Geld an jeder Grenze

`BigDecimal` ist nicht nur der Feldtyp der Entitaet, sondern der Typ auf dem **ganzen Weg**.
Im Bestand heisst das Feld durchgaengig `priceEuro`:

| Stelle | Beispiel |
|---|---|
| Entitaet | `Seminar.priceEuro`, mit `@Column(precision = 10, scale = 2)` |
| Eingabe-DTO | `CreateSeminarRequest.priceEuro`, mit `@NotNull @Positive` |
| Ausgabe-DTO | `SeminarResponse.priceEuro` |

Beim Schreiben:

- `import java.math.BigDecimal;` sofort mitsetzen, nicht nachtraeglich.
- Ein neues Geldfeld an der Entitaet braucht `precision` und `scale` in `@Column`.
- Nie zwischendurch nach `double` rechnen -- kein `doubleValue()`, um zu multiplizieren.
  Rechnen mit `add`, `multiply`, `compareTo`.
- Vergleiche mit `compareTo(...) == 0`, nicht mit `equals`.

## Schritt 4 -- Logger statt Konsole

Es gibt genau ein Vorbild im Bestand, `SeedDataInitializer`:

```java
import org.jboss.logging.Logger;

private static final Logger LOG = Logger.getLogger(SeedDataInitializer.class);
```

Dieselben zwei Zeilen fuer eine neue Klasse uebernehmen, Klassennamen tauschen. Kein
`System.out` zum Zwischenschauen -- auch nicht kurz, denn dann steht es im Commit.

## Schritt 5 -- selbst pruefen, was das Gate nicht sieht

Das Gate ist eine **Heuristik**, sein Kopfkommentar in `tools/check-conventions.py` sagt
das selbst. Ein gruenes Gate ist kein Beweis. Diese Luecken traegt der Schreibende:

| Luecke | Folge beim Schreiben |
|---|---|
| Regel 1 wird **nur** in Dateien auf `*Repository.java` geprueft | eine Abfrage in einem `*Service` oder einer `*Resource` wird nie beanstandet |
| geprueft werden nur die nackten Panache-Aufrufe `find(`, `list(`, `count(`, `delete(`, `stream(` | `listAll(...)`, `findById(...)`, `deleteById(...)` sind unsichtbar -- so kommen `listOrderedByStartDate` und `listOrderedByBookedAt` ungeprueft durch |
| gesucht wird das Wort `mandant` **irgendwo** in der Anweisung | ein Parameter namens `mandant`, der im Abfrage-String fehlt, genuegt dem Gate |
| Regel 2 greift nur bei Feldnamen mit `price`, `preis`, `amount`, `betrag`, `total`, `cost`, `fee` | `double gebuehr`, `double honorar`, `double rabatt` fallen durch |
| Regel 2 braucht `name;` oder `name=` | ein Rueckgabetyp wie `public double getPreis()` faellt durch |
| Kommentarzeilen werden uebersprungen | in `//` verpackter Code faellt durch |

Lies deine neue Methode also einmal gegen diese Liste, bevor du dich auf den Exit-Code
verlaesst.

## Schritt 6 -- Gate und Tests

```bash
python3 tools/check-conventions.py --json
mvn -o test
python3 tools/check-format.py --fix
```

Der Vertrag von `--json` steht im Kopfkommentar von `tools/check-conventions.py`; die
Felder sind in `checking-conventions` tabelliert.

**Das Kriterium ist nicht `"exit": 0`.** Der Bestand ist absichtlich rot. Das Kriterium ist:
in `verstoesse[]` steht **kein Eintrag, dessen `datei` deine Datei ist**, und die Zahl der
Eintraege ist unveraendert. Kommt ein Eintrag hinzu, gehoert er dir -- dann nach
`checking-conventions` wechseln und ihn beheben.

`mvn -o test` muss gruen sein, `check-format.py` mit `exit 0` enden.

## Abschluss

Melde: welche Schicht, wie der Mandant durchgereicht wird, welche Gate-Befunde vorher und
nachher offen sind, und ob `mvn -o test` gruen ist.
