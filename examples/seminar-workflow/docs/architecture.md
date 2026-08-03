# Architektur

Die **eine Wahrheit** über den Aufbau dieses Projekts. `CLAUDE.md`, die Rules und
die RFCs verweisen hierher, statt es je eigenständig zu behaupten.

## Aufbau

Ein Maven-Modul, keine Schichtung auf Vorrat. Genau eine Trennlinie:

```
src/main/java/at/cgsit/ctrain/seminarapp/
  Seminar.java              Fachlogik — rechnet, kennt kein JSON
  api/SeminarResource.java  Schnittstelle — dünner Adapter, rechnet nicht
```

## Benennung

- REST-Klassen heißen `<Fachbegriff>Resource` und liegen im Unterpackage `api`.
- Testklassen heißen `<Klasse>Test`.
- Antwort- und Anfrage-Typen sind Records und liegen bei der Resource,
  nicht im Fachpaket.

## Regeln, die immer gelten

- **Die Fachlogik kennt kein JSON.** Keine Jakarta-Annotationen, kein Jackson,
  keine HTTP-Statuscodes unterhalb von `api/`.
- **Ein Seminar wird nie überbucht.** Freie Plätze sind nie negativ.
  Das ist eine Invariante, keine Validierung — sie gilt auch dann, wenn
  jemand die Resource umgeht.
- **Keine Datenbank.** Daten liegen im Speicher, nach den Regeln unten.
  Wer eine Datenbank einführen will, braucht einen RFC.
- **Keine Oberfläche.** Bedient wird über REST.

## Persistenz — die Ablage im Speicher

Verbindlich. Wer Zustand hält, hält ihn **so** — sonst erfindet jede
Implementierung ihre eigene Variante.

**Ort und Form.** Zustand lebt in einem CDI-Bean im Unterpackage `store`,
benannt `<Fachbegriff>Store`:

```
src/main/java/at/cgsit/ctrain/seminarapp/
  Seminar.java                Fachlogik
  store/SeminarStore.java     Ablage
  api/SeminarResource.java    Schnittstelle
```

**Die fünf Regeln:**

1. **`@ApplicationScoped`**, nicht `static`. Statische Felder sind für Quarkus
   unsichtbar, nicht ersetzbar und im Test nicht kontrollierbar.
2. **`ConcurrentHashMap`**, nicht `HashMap`. Der Dienst beantwortet Anfragen
   nebenläufig; eine `HashMap` verliert dort still Einträge.
3. **Kennungen aus `AtomicLong`, beginnend bei 1.** Kein `UUID` (nicht lesbar
   in Testausgaben), kein `map.size() + 1` (vergibt nach dem Löschen doppelt).
4. **Der Store rechnet nicht.** Er legt ab, findet und zählt. Fachliche
   Prüfungen — etwa ob ein Seminar voll ist — gehören in die Fachlogik.
   Sonst wandert die Invariante in die Ablage und lässt sich nicht mehr
   isoliert testen.
5. **Eine `leeren()`-Methode, ausschließlich für Tests.** Sie leert die Map
   *und* setzt den Zähler zurück.

**Der Store gibt `Optional` zurück, nie `null`.** Ob daraus ein 404 wird,
entscheidet die Resource — der Store kennt keine Statuscodes.

### Testisolation — der Punkt, an dem es sonst schiefgeht

`@QuarkusTest` startet die Anwendung **einmal** für alle Testklassen. Ein
`@ApplicationScoped`-Bean überlebt damit den einzelnen Test, und Zustand aus
Test A steht in Test B.

Jede Testklasse, die den Store benutzt, braucht deshalb:

```java
@Inject
SeminarStore store;

@BeforeEach
void zuruecksetzen() {
    store.leeren();
}
```

> **Nachgestellt am 2026-07-28.** Ohne das `@BeforeEach` schlägt ein Test, der
> auf leeren Zustand prüft, mit `expected: <0> but was: <2>` fehl — abhängig
> von der Reihenfolge, in der die Tests laufen. Das ist der unangenehmste
> Fehler dieser Sorte: Er erscheint erst, wenn ein zweiter Test dazukommt,
> und sieht dann nach einem Fehler im *neuen* Test aus.

## Warum es so ist

Die Trennung `Fachlogik` / `api` ist der kleinste Schnitt, der die Invariante
schützt: Solange die Fachlogik kein JSON kennt, kann kein Endpunkt sie
versehentlich umgehen. Mehr Schichten würden hier nichts schützen, was nicht
schon geschützt ist — sie wären Muster auf Vorrat.

## Was hier fehlt, und was das bedeutet

**Es gibt keine Oberfläche.** Im Vorbild liegt neben Fachlogik, Schnittstelle
und Doku eine vierte Ebene — ein Web-Frontend —, und **jede** Änderung muss sie
mitkreuzen: eigenes Artefakt, eigenes Gate, eigener Review.

Hier sind es drei Ebenen statt vier. Wo im RFC *Schnittstelle* steht, stünde
dort *Schnittstelle und Oberfläche*.

Das ist bewusst weggelassen und keine Nachlässigkeit — aber es erklärt den
Größenunterschied: Nicht das Vorbild ist aufgeblasen, es trägt eine
Ebene mehr. **Jede zusätzliche Wahrheits-Ebene multipliziert die Gates, sie
addiert sie nicht.** Genau daran wächst ein Ablauf von sechs auf zwanzig
Schritte.

**Und es gibt keinen Server.** Phase 6 legt das Artefakt nach
`release/<version>/` — ein Ordner, kein Ziel. Damit fehlt alles, was einen
Deploy riskant macht: laufende Nutzer, Rückrollbarkeit, Zustand in einer
Datenbank, ein Stand, der sich nicht einfach überschreiben lässt. Im Vorbild
hängen daran mehrere Ausrollwege, ein Freigabe-Gate und eine Prüfung, ob die
laufende Anwendung danach wirklich die neue Version ist.

Was hier trotzdem echt ist: **die Abnahme.** Das Abgelegte muss außerhalb des
Projekts starten. Ein Deploy, dessen Ergebnis niemand startet, ist eine
Dateikopie.

## Was daran hängt

| Wer | Wofür |
|-----|-------|
| `CLAUDE.md` | beschreibt dem Agenten das Projekt und verweist hierher |
| `.claude/rules/java-conventions.md` | verweist für Ablage und Benennung hierher |
| `.claude/rules/api-rules.md` | sein `paths:`-Eintrag `**/api/*Resource.java` **ist** diese Konvention in Musterform |
| `docs/rfcs/*.md` | der Abschnitt *Architektur-Auswirkung* misst sich an diesem Dokument |

**Sollbruchstelle:** Wer `api/` aufgibt, muss den `paths:`-Eintrag mitziehen.
Sonst lädt `api-rules.md` nie wieder — ohne Fehler, ohne Warnung.
