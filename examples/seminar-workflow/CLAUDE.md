# ctrain-seminar-app

## Fachlich
Kleine Seminarverwaltung. Seminare mit Kapazität anlegen, freie
Plätze berechnen, später Buchungen. Ein Seminar wird nie
überbucht; freie Plätze sind nie negativ.

## Stack
- Java 21, Build mit Maven
- Quarkus 3.20.6 (Extension `rest-jackson`), Dev-Modus über
  `mvn quarkus:dev`
- Tests mit JUnit 5 (Jupiter), Lauf über `mvn test`; REST-Endpunkte mit
  `@QuarkusTest` und RestAssured
- Persistenz: keine Datenbank. Zustand liegt im Speicher — die verbindlichen
  Regeln dafür stehen in `docs/architecture.md`, Abschnitt *Persistenz*
- Keine Oberfläche; bedient wird über REST
- Schnittstelle: REST/JSON. `GET /seminare/freie-plaetze`
  mit Query-Parametern `kapazitaet` und `gebucht`.
  Die Resource ist ein dünner Adapter, die Fachlogik bleibt
  in `Seminar`.

## Konventionen
- Package `at.cgsit.ctrain.seminarapp`
- **Ablage und Benennung: `docs/architecture.md`.** Dort steht die eine
  Wahrheit; hier wird sie nicht wiederholt.
- KISS: die einfachste Lösung, die den Test grün macht.
  Keine Muster auf Vorrat, keine Abstraktion ohne zweiten Fall.
- DRY: Wiederholung auflösen, wenn sie zum dritten Mal auftritt —
  nicht früher.
- Jede Fachlogik bekommt einen Unit-Test. Kein Test, keine Übergabe.

## Ablauf für Änderungen

Nicht jede Änderung, aber jede, die Fachlogik oder Schnittstelle berührt,
geht durch sechs Phasen. Der Ablauf steht ausführbar in
`docs/rfcs/README.md`; hier nur die Kurzform:

| # | Phase | Artefakt |
|---|-------|----------|
| 1 | Ticket | `tasks/tickets/T-NNN-*.md` — was gebraucht wird |
| 2 | Analyse | `docs/rfcs/NNN-*.md`, Status `Draft` — was und warum |
| 3 | Review | Review-Notiz im RFC, Status `In Review` |
| 3a | **Design-Freigabe** | gesetzter Haken im RFC, Status `In Progress` — **davor keine Zeile Code** |
| 4 | Umsetzung | Code + Test |
| 5 | Closeout | Status `Done`, ggf. Eintrag in `tasks/lessons.md` |
| 6 | Deploy | `release/<version>/` — lauffähiges Artefakt |

**Werkzeug:** `/rfc` für Phase 2, 3, 3a und 5 · `/implement` für Phase 4 ·
`/ship` für Test und Commit am Ende von Phase 4 · `/deploy` für Phase 6 ·
Subagent `architecture-reviewer` für das Urteil im Review.

**Das Design-Gate (3a) setzt kein Agent von sich aus.** Es ist die einzige
Stelle im Ablauf, an der ausdrücklich ein Mensch entscheidet — weil eine
Korrektur davor einen Satz kostet und danach den halben Code.

**`/ship` committet und pusht nicht; `/deploy` veröffentlicht und committet
nicht.** Testen, Sichern und Veröffentlichen sind drei Entscheidungen.

**Die vier Wahrheiten** — wo was steht, und was es NICHT sagt:

| Datei | sagt | sagt nicht |
|-------|------|------------|
| `CLAUDE.md` | was das Projekt ist | wie es gebaut ist |
| `docs/architecture.md` | wie es gebaut ist, und warum so | was sich gerade ändert |
| `docs/rfcs/NNN-*.md` | was sich ändert und warum | was in der Vergangenheit schiefging |
| `tasks/lessons.md` | was schiefging, mit Datum | was gilt |

**Regeln entstehen aus Vorfällen, nicht aus Prinzipien.** Wer eine Regel
ergänzt, trägt ihren Auslöser in `tasks/lessons.md` nach. Eine Regel ohne
Vorfall ist Zeremonie und wird nach zwei Wochen ignoriert.

## Was garantiert ist, und was nur gebeten

- **Rules** (`.claude/rules/`) sind Bitten: Sie laden bei passenden Dateien
  und wirken über den Kontext.
- **Hooks** (`.claude/hooks/`) sind Code: `no-system-out.sh` meldet
  `System.out` in Java-Dateien, `rfc-gate.py` meldet einen RFC, der einen
  Status behauptet, ohne den Nachweis zu tragen.
- Beide Hooks laufen als `PostToolUse` — **nach** dem Schreiben. Sie melden,
  sie verhindern nicht. Wer verhindern will, braucht `PreToolUse`.
