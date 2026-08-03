# Das Beispiel-Plugin liegt in einem eigenen Repository

Begleitmaterial zum Erweiterungsdeck **ext-05 Plugin-Entwicklung**.

Das Plugin `cgs-demo` und sein Katalog liegen **nicht mehr hier**, sondern öffentlich:

**<https://github.com/chris-cgsit/cgsit-claude-plugins>**

---

## Warum es umgezogen ist

Zwei Gründe, beide inhaltlich:

1. **`.claude-plugin/marketplace.json` muss im Repository-Wurzelverzeichnis liegen.** Hier
   lag es unter `examples/demo-plugin-marketplace/` — damit war der Katalog über
   `/plugin marketplace add owner/repo` **nicht erreichbar**, weil Claude Code ihn dort nicht
   sucht. Nur der lokale Pfad funktionierte.
2. **Dieses Repository ist privat** und muss es bleiben (`_uebergabe/` enthält den
   Kundenvertrag). Teilnehmer:innen können daraus nichts installieren.

Damit war die Remote-Installation — der Weg, den ext-05 als *echten Verteilweg* lehrt — nur
beschreibbar, nicht vorführbar. Jetzt ist sie beides.

---

## Installieren

**Remote:**

```
/plugin marketplace add chris-cgsit/cgsit-claude-plugins
/plugin install cgs-demo@cgs-training
```

**Lokal aus einer Kopie** — der Standard im Kursraum, weil ohne Netz, ohne Konto und ohne
Rate-Limits:

```bash
git clone https://github.com/chris-cgsit/cgsit-claude-plugins.git
```

```
/plugin marketplace add ./cgsit-claude-plugins
/plugin install cgs-demo@cgs-training
```

> **Beide Wege sind am 2026-07-29 durchgespielt worden.** Der Remote-Weg lief
> nicht-interaktiv über `claude plugin marketplace add` und `claude plugin install`; danach
> stand `cgs-demo@cgs-training` mit Version `0.1.0` in `claude plugin list`, alle acht
> Komponentendateien lagen im Cache, und `enabledPlugins` trug den Eintrag. Der
> Katalogname heißt seit dem Umzug `cgs-training`, nicht mehr `cgs-training-local`.

---

## Was im Kurs damit gezeigt wird

Das Plugin bündelt je **eine** Komponente jeder Art — Skill, Command, Subagent, Hook,
MCP-Eintrag — und bleibt damit vorlesbar. Aufbau, erwartete Beobachtungen nach der
Installation und die zwei absichtlich sichtbaren Einschränkungen stehen in der README des
Plugin-Repositorys.

Ein Zusammenspiel, das sich vorführen lässt, ohne es zu konstruieren: der Link-Prüfer des
Plugins findet den absichtlich gepflanzten Windows-Pfad im Skill `helper` von
`examples/agent-scaffolding` (Erweiterung 1).

```bash
python3 <plugin-repo>/cgs-demo/scripts/check-links.py examples/agent-scaffolding
```

```
FEHL  .claude/skills/helper/SKILL.md:10  Link 'docs\overview.md' zeigt ins Leere
22 Dateien geprueft, 1 kaputter Link
```

Funktioniert aus dem geklonten Repository **und** aus dem installierten Plugin heraus.

---

## Lizenz

Für das Plugin-Repository ist **keine** Lizenz erklärt — damit gilt das gesetzliche
Urheberrecht. Die frühere `"license": "MIT"`-Angabe im Manifest wurde beim Umzug entfernt,
weil das eine Entscheidung des Rechteinhabers ist und nicht Teil eines Umzugs. Soll MIT
gelten, gehören Feld und eine `LICENSE`-Datei dort hinein.
