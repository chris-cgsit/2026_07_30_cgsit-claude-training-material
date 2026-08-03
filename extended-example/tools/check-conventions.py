#!/usr/bin/env python3
"""Konventions-Gate. Prueft die drei Regeln, die dieses Projekt traegt.

    python3 tools/check-conventions.py           lesbar fuer Menschen
    python3 tools/check-conventions.py --json    maschinenlesbar fuer Skills

DER VERTRAG -- darauf darf sich ein aufrufender Skill verlassen:

    Exit-Code 0 = keine Verstoesse
               1 = Verstoesse gefunden
               2 = Aufruffehler (falsche Argumente, Verzeichnis fehlt)

    --json schreibt genau ein Objekt auf stdout:

    {
      "gate": "conventions",
      "exit": 1,
      "geprueft": 26,
      "verstoesse": [
        {
          "regel": "mandant" | "geld" | "logging",
          "datei": "at/cgs/.../SeminarRepository.java",
          "zeile": 19,
          "gefunden": "list(\"startDate > ?1\", ...)",
          "erwartet": "der Mandant gehoert in JEDE Abfrage"
        }
      ]
    }

    Auch bei Exit 2 ist die Ausgabe ein gueltiges Objekt -- dann mit
    "verstoesse": [] und einem Feld "fehler". Ein Aufrufer muss nie raten,
    ob er JSON bekommt oder nicht.

Regel 1 -- MANDANT: Jede Abfrage im Repository muss den Mandanten einbeziehen.
  Eine Abfrage, die ihn vergisst, liefert die Daten eines anderen Mandanten.
  Das ist eine HEURISTIK: geprueft wird, ob in derselben Anweisung 'mandant'
  vorkommt. Sie findet die typische Vergesslichkeit, ist aber kein Beweis --
  ein Review durch einen Menschen oder Subagenten bleibt noetig.

Regel 2 -- GELD: Betraege sind BigDecimal, nie double oder float.

Regel 3 -- LOGGING: kein System.out und kein System.err in src/main.
"""
import json
import re
import sys
from pathlib import Path

WURZEL = Path(__file__).resolve().parent.parent / "src/main/java"

GELD_WORTE = ("price", "preis", "amount", "betrag", "total", "cost", "fee")
GELD_FELD = re.compile(r"\b(?:private|protected|public)?\s*(double|float)\s+(\w+)\s*[;=]")
KONSOLE = re.compile(r"\bSystem\.(out|err)\s*\.")
ABFRAGE = re.compile(r"\b(find|list|count|delete|stream)\s*\(")


def pruefe(pfad):
    """Liefert eine Liste von Verstoss-Objekten -- die Struktur des Vertrags."""
    findings = []
    rel = pfad.relative_to(WURZEL)
    zeilen = pfad.read_text(encoding="utf-8", errors="replace").splitlines()
    ist_repo = pfad.name.endswith("Repository.java")

    for nr, zeile in enumerate(zeilen, 1):
        nackt = zeile.strip()
        if nackt.startswith(("//", "*", "/*")):
            continue

        m = GELD_FELD.search(zeile)
        if m and any(w in m.group(2).lower() for w in GELD_WORTE):
            findings.append({
                "regel": "geld",
                "datei": str(rel),
                "zeile": nr,
                "gefunden": f"{m.group(1)} {m.group(2)}",
                "erwartet": "BigDecimal, plus Import java.math.BigDecimal",
            })

        if KONSOLE.search(zeile):
            findings.append({
                "regel": "logging",
                "datei": str(rel),
                "zeile": nr,
                "gefunden": nackt[:70],
                "erwartet": "ein Logger, oder die Zeile entfernen",
            })

        if ist_repo and ABFRAGE.search(zeile) and "mandant" not in zeile.lower():
            # Fortsetzungszeilen mitlesen: die Anweisung endet erst am Semikolon.
            block = zeile
            k = nr
            while ";" not in block and k < len(zeilen):
                block += " " + zeilen[k].strip()
                k += 1
            if "mandant" not in block.lower():
                findings.append({
                    "regel": "mandant",
                    "datei": str(rel),
                    "zeile": nr,
                    "gefunden": nackt[:70],
                    "erwartet": "der Mandant gehoert in JEDE Abfrage -- sonst "
                                "liefert die Abfrage fremde Daten",
                })
    return findings


def ausgeben(als_json, code, geprueft, findings, fehler=None):
    """Die einzige Stelle, die schreibt -- damit der Vertrag an einem Ort steht."""
    if als_json:
        objekt = {"gate": "conventions", "exit": code,
                  "geprueft": geprueft, "verstoesse": findings}
        if fehler:
            objekt["fehler"] = fehler
        print(json.dumps(objekt, ensure_ascii=False, indent=2))
        return code

    if fehler:
        print(f"FEHL  {fehler}", file=sys.stderr)
        return code
    for v in findings:
        print(f"FEHL  {v['datei']}:{v['zeile']}  [{v['regel']}]")
        print(f"      gefunden: {v['gefunden']}")
        print(f"      erwartet: {v['erwartet']}")
    print(f"{geprueft} Dateien geprueft, {len(findings)} Verstoesse")
    return code


def main(argv):
    als_json = "--json" in argv
    if not WURZEL.is_dir():
        return ausgeben(als_json, 2, 0, [], f"{WURZEL} nicht gefunden")

    dateien = sorted(WURZEL.rglob("*.java"))
    findings = []
    for f in dateien:
        findings.extend(pruefe(f))

    return ausgeben(als_json, 1 if findings else 0, len(dateien), findings)


if __name__ == "__main__":
    sys.exit(main(sys.argv))
