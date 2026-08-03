#!/usr/bin/env python3
"""Prueft zwei Konventionen aus dem Skill java-conventions.

Die Meldungen sind absichtlich ausfuehrlich: sie nennen Datei, Zeile, den
gefundenen Text und die erwartete Form, damit ein Agent den Verstoss ohne
Rueckfrage beheben kann.

Exit-Code 0 = keine Verstoesse, 1 = Verstoesse gefunden, 2 = Aufruffehler.
"""
import re
import sys
from pathlib import Path

# Feldnamen, die einen Geldbetrag bezeichnen. Erweiterbar -- die Liste ist
# klein, weil dieses Beispielprojekt klein ist.
MONEY_WORDS = ("price", "amount", "total", "betrag", "cost", "fee")

MONEY_FIELD = re.compile(
    r"\b(?:private|protected|public)?\s*(double|float)\s+(\w+)\s*[;=]"
)
CONSOLE_LOG = re.compile(r"\bSystem\.(out|err)\s*\.")


def check_file(path, root):
    findings = []
    rel = path.relative_to(root)
    for lineno, line in enumerate(path.read_text(encoding="utf-8",
                                                 errors="replace").splitlines(), 1):
        if line.lstrip().startswith(("//", "*", "/*")):
            continue

        m = MONEY_FIELD.search(line)
        if m and any(w in m.group(2).lower() for w in MONEY_WORDS):
            findings.append(
                f"FEHL  {rel}:{lineno}  Geldbetrag als '{m.group(1)}' deklariert: "
                f"'{m.group(2)}'.\n"
                f"      Erwartet: 'private BigDecimal {m.group(2)};' plus Import "
                f"'java.math.BigDecimal'.\n"
                f"      Getter und Setter mitziehen."
            )

        m = CONSOLE_LOG.search(line)
        if m:
            findings.append(
                f"FEHL  {rel}:{lineno}  Ausgabe ueber 'System.{m.group(1)}' in "
                f"src/main.\n"
                f"      Erwartet: ein Logger des Frameworks, oder die Zeile "
                f"entfernen, wenn sie nur beim Entwickeln geholfen hat."
            )
    return findings


def main(argv):
    if len(argv) != 2:
        print("usage: validate-conventions.py <verzeichnis>", file=sys.stderr)
        return 2

    root = Path(argv[1])
    if not root.is_dir():
        print(f"FEHL  {root} ist kein Verzeichnis", file=sys.stderr)
        return 1

    findings = []
    for f in sorted(root.rglob("*.java")):
        findings.extend(check_file(f, root))

    for f in findings:
        print(f)
    print(f"{len(findings)} Verstoesse")
    return 1 if findings else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
