#!/usr/bin/env python3
"""PostToolUse-Hook — RFC-Gate.

Haertet die Status-Gates aus docs/rfcs/README.md von reiner Disziplin zu einem
pruefbaren Artefakt: Sobald ein RFC einen gegateten Status behauptet, muss der
zugehoerige Nachweis im Dokument stehen.

  In Review / Accepted  -> Review-Notiz mit Datum unter "## Review"
  In Progress           -> gesetzter Haken unter "## Design-Freigabe"
  Done                  -> Closeout-Notiz mit Datum unter "## Closeout"

Was der Hook KANN: pruefen, DASS der Nachweis da ist.
Was er NICHT kann: beurteilen, OB das Review gut war. Das bleibt beim
architecture-reviewer-Subagenten und beim Menschen.

Fehlalarm-Vermeidung (ein Hook, der falsch anschlaegt, wird abgeschaltet):
  - laeuft NUR auf docs/rfcs/NNN-*.md, nicht auf README/TEMPLATE
  - bei Status Draft: still (am Entwurf wird noch geschrieben)
  - faellt bei jedem eigenen Fehler OFFEN aus (exit 0)

PostToolUse = der Edit ist schon passiert. exit 2 ist Rueckmeldung, kein Riegel.
"""
import json
import os
import re
import sys

try:
    payload = json.load(sys.stdin)
except Exception:
    sys.exit(0)

fp = payload.get("tool_input", {}).get("file_path", "")
if not fp:
    sys.exit(0)

name = os.path.basename(fp)
# Nur echte RFCs: dreistellige Nummer, Bindestrich, .md
if not re.match(r"^\d{3}-.*\.md$", name):
    sys.exit(0)
if "docs/rfcs/" not in fp.replace("\\", "/"):
    sys.exit(0)

try:
    text = open(fp, encoding="utf-8", errors="replace").read()
except Exception:
    sys.exit(0)  # Datei weg oder unlesbar -> fail open

m = re.search(r"^\*\*Status:\*\*\s*(.+?)\s*$", text, re.M)
if not m:
    sys.stderr.write(
        f"{name}: kein Status-Feld gefunden.\n"
        "  Erwartet eine Zeile '**Status:** <Draft|In Review|Accepted|In Progress|Done>'\n"
        "  Vorlage: docs/rfcs/TEMPLATE.md"
    )
    sys.exit(2)

status = m.group(1).strip()
if status == "Draft":
    sys.exit(0)  # am Entwurf wird noch geschrieben

DATUM = r"\d{4}-\d{2}-\d{2}"


def abschnitt(titel):
    """Text des Abschnitts '## <titel>' bis zur naechsten Ueberschrift."""
    m = re.search(rf"^##\s+{titel}\s*$(.*?)(?=^#{{1,2}}\s|\Z)", text, re.M | re.S)
    return m.group(1) if m else ""


def hat_nachweis(titel):
    body = abschnitt(titel)
    # Vorlagen-Platzhalter zaehlt nicht als Nachweis
    body = re.sub(r"YYYY-MM-DD", "", body)
    return bool(re.search(DATUM, body)) and len(body.strip()) > 40


def hat_freigabe():
    """Design-Gate: Haken gesetzt UND ein echtes Datum daneben."""
    body = re.sub(r"YYYY-MM-DD", "", abschnitt("Design-Freigabe"))
    haken = [z for z in body.splitlines() if re.match(r"\s*-\s*\[[xX]\]", z)]
    return any(re.search(DATUM, z) for z in haken)


befunde = []
if status in ("In Review", "Accepted") and not hat_nachweis("Review"):
    befunde.append(
        f"  Status '{status}' verlangt eine Review-Notiz mit Datum unter '## Review'.\n"
        "  Weg dorthin: /rfc review NNN  (beauftragt den architecture-reviewer)"
    )
if status == "In Progress" and not hat_freigabe():
    befunde.append(
        "  Status 'In Progress' verlangt den gesetzten Haken unter '## Design-Freigabe'\n"
        "  - mit Datum. Das ist das Gate: davor keine Zeile Code.\n"
        "  Weg dorthin: /rfc freigabe NNN"
    )
if status == "Done" and not hat_nachweis("Closeout"):
    befunde.append(
        "  Status 'Done' verlangt eine Closeout-Notiz mit Datum unter '## Closeout'.\n"
        "  Weg dorthin: /rfc closeout NNN"
    )

if befunde:
    sys.stderr.write(
        f"RFC-Gate: {name} behauptet Status '{status}', der Nachweis fehlt.\n"
        + "\n".join(befunde)
        + "\n  Der Hook prueft, DASS der Nachweis da ist - nicht, ob er gut ist."
    )
    sys.exit(2)

sys.exit(0)
