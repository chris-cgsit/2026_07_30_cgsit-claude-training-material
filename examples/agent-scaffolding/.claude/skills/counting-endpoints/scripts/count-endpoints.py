#!/usr/bin/env python3
"""Zaehlt JAX-RS-Endpunkte pro Resource-Klasse.

Bewusst ohne Abhaengigkeiten: laeuft mit jedem Python 3 ohne Installation.
"""
import re
import sys
from pathlib import Path

# Die JAX-RS-Methodenannotationen. Kein Vollstaendigkeitsanspruch auf HTTP --
# das sind die, die in diesem Projekt vorkommen koennen.
METHOD_ANNOTATIONS = ("GET", "POST", "PUT", "DELETE", "PATCH", "HEAD", "OPTIONS")


def count_in_file(path):
    text = path.read_text(encoding="utf-8", errors="replace")
    return {a: len(re.findall(r"^\s*@" + a + r"\b", text, re.MULTILINE))
            for a in METHOD_ANNOTATIONS}


def main(argv):
    if len(argv) != 2:
        print("usage: count-endpoints.py <verzeichnis>", file=sys.stderr)
        return 2

    root = Path(argv[1])
    if not root.is_dir():
        # Fehler hier loesen, nicht an das Modell weiterreichen.
        print(f"FEHL  {root} ist kein Verzeichnis", file=sys.stderr)
        return 1

    files = sorted(root.rglob("*Resource.java"))
    if not files:
        print(f"Keine *Resource.java unter {root} gefunden. 0 Endpunkte.")
        return 0

    total = 0
    for f in files:
        counts = count_in_file(f)
        n = sum(counts.values())
        total += n
        detail = ", ".join(f"{a} {c}" for a, c in counts.items() if c)
        print(f"{f.relative_to(root)}: {n} Endpunkte ({detail})")

    print(f"Summe: {total} Endpunkte in {len(files)} Resource-Klassen")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
