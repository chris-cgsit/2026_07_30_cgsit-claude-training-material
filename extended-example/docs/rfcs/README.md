# RFCs

Index aller RFCs dieses Projekts. **Der Skill `/rfcs` pflegt diese Tabelle** — beim Anlegen
kommt eine Zeile dazu, bei jedem Statuswechsel wird sie mitgezogen.

Ein RFC ist ein **Spezifikationsdokument**: es beschreibt eine Architekturentscheidung, einen
Umbauplan oder ein Arbeitspaket, liegt im Repository und wird neben dem Code committet.

## Konfiguration dieses Projekts

**Kein Ticketsystem** (`[TICKET_SYSTEM]` = none). Ein RFC ist hier ausschließlich eine Datei
plus eine Zeile in dieser Tabelle — es gibt keine verknüpften Issues. Alle Ticket-Schritte im
Skill entfallen.

**Kein Deploy** (`[DEPLOY_MODEL]` = manual). Ein Merge macht nichts live. Ein RFC bleibt nach
dem Merge auf **In Review** und geht erst nach einem geprüften Deploy auf **Done**.

## Status

| Status | Bedeutung |
|---|---|
| `Draft` | Entwurf, noch nicht freigegeben |
| `Accepted` | freigegeben, bereit zur Umsetzung |
| `In Progress` | in Arbeit |
| `In Review` | umgesetzt, Review offen |
| `Done` | abgeschlossen |
| `Rejected` | verworfen |

## Übersicht

| RFC | Titel | Typ | Status | Autor | Erstellt |
|---|---|---|---|---|---|
| — | *noch keine RFCs* | — | — | — | — |

## Womit man anfängt

```
/rfcs new "Titel des Vorhabens"
```

Der Skill führt durch einen Intake: Typ, Komplexität, Priorität, dann die Beschreibung,
dann leitet er die betroffenen Module **selbst** aus dem Code her und lässt sie bestätigen.
Vorlage ist [`.claude/skills/rfcs/TEMPLATE.md`](../../.claude/skills/rfcs/TEMPLATE.md) —
sie liegt beim Skill, nicht hier, damit `/rfcs` mitsamt seiner Vorlage in ein anderes
Repository kopiert werden kann. Die Regeln dahinter stehen in
[`../rfc-planning-discipline.md`](../rfc-planning-discipline.md).

Wann überhaupt ein RFC und wann nicht, entscheidet die Tabelle im Skill — Faustregel: im
Zweifel RFC. Dreißig Zeilen zu schreiben ist billig; die Entwurfsabsicht später aus der
Commit-Historie zu rekonstruieren ist teuer.
