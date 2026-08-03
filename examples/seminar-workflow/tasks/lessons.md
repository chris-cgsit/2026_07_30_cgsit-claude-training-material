# Lessons Learned

Datierte Einträge. **Jede Regel in diesem Projekt hat hier ihren Auslöser** —
eine Regel aus Schmerz wird befolgt, eine Regel aus Prinzip wird ignoriert.

Neue Einträge kommen **oben** dazu.

---

## 2026-07-28 — Zustand sickert zwischen Tests durch, reihenfolgeabhängig

**Was passiert ist:** Beim Vorbereiten der Ablage im Speicher zeigte sich:
`@QuarkusTest` startet die Anwendung **einmal** für alle Testklassen. Ein
`@ApplicationScoped`-Bean überlebt damit den einzelnen Test. Ein Test, der auf
leeren Zustand prüft, schlägt mit `expected: <0> but was: <2>` fehl — je
nachdem, welcher Test vorher lief.

**Was daraus folgte:** Der Abschnitt *Persistenz* in `docs/architecture.md`
schreibt eine `leeren()`-Methode vor und ein `@BeforeEach` in jeder
Testklasse, die den Store benutzt.

**Was wir dabei gelernt haben:** Der Fehler erscheint erst, wenn ein zweiter
Test dazukommt — und sieht dann nach einem Fehler im *neuen* Test aus. Genau
deshalb steht die Regel in der Architektur und nicht im Kopf: Wer sie erst
nach dem Vorfall lernt, sucht an der falschen Stelle.

---

## 2026-07-28 — `System.out` landet im Code, ohne dass es jemand merkt

**Was passiert ist:** Beim Ergänzen einer Debug-Ausgabe wanderte ein
`System.out.println` in die Fachlogik und wäre dort geblieben. Niemand hätte
es beim Review gesehen — es war eine Zeile unter vielen.

**Was daraus folgte:** `.claude/hooks/no-system-out.sh` als `PostToolUse`-Hook.
Er meldet jedes `System.out` in einer `.java`-Datei zurück.

**Was wir dabei gelernt haben:** `PostToolUse` läuft **nach** dem Schreiben —
die Zeile steht bereits im Code, wenn die Meldung kommt. Der Hook ist ein
Hinweis, kein Riegel. Wer wirklich verhindern will, braucht `PreToolUse`.
Und: `exit 1` blockt nicht und meldet nichts; nur `exit 2` spricht mit dem
Modell.

---

## 2026-07-28 — Die Regel für REST-Klassen griff nie, und nichts meldete sich

**Was passiert ist:** `.claude/rules/api-rules.md` hatte einen `paths:`-Eintrag,
der auf einen Klassennamen zeigte, den niemand aufgeschrieben hatte —
`SeminarResource` entstand nur, weil die Quarkus-Konvention dorthin führt.
`SeminarController` wäre genauso plausibel gewesen, und dann hätte die Regel
**nie** geladen. Ohne Fehler, ohne Warnung.

**Was daraus folgte:** Die Ablage steht jetzt in `docs/architecture.md`, und
zwar **bevor** Code entsteht. Die Rule verweist dorthin, statt sie zu
wiederholen.

**Was wir dabei gelernt haben:** Ein Werkzeug, das auf einer ungeschriebenen
Annahme steht, versagt still. „Das macht das Modell schon richtig" ist keine
Konvention, sondern eine Wette.
