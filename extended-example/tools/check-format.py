#!/usr/bin/env python3
"""Formatierungs-Gate. Ohne Fremdabhaengigkeit, laeuft offline.

Geprueft wird, was sich eindeutig entscheiden laesst -- keine Geschmacksfragen:
Tabulatoren, Leerzeichen am Zeilenende, Zeilenlaenge, fehlende Schlusszeile,
Windows-Zeilenenden und mehr als eine Leerzeile hintereinander.

    python3 tools/check-format.py            nur pruefen
    python3 tools/check-format.py --fix      beheben, dann erneut pruefen

Exit-Code 0 = sauber, 1 = Verstoesse (oder behoben, dann 0 nach --fix).

In einem echten Projekt nimmt man hierfuer Spotless oder das
formatter-maven-plugin. Das ist bewusst NICHT eingebaut: beide muessen beim
ersten Lauf aus dem Netz geladen werden, und dieses Projekt soll offline
funktionieren. Wer es produktiv nutzt, ersetzt dieses Skript.
"""
import sys
from pathlib import Path

MAX_LEN = 120
WURZEL = Path(__file__).resolve().parent.parent / "src"


def pruefe(pfad):
    roh = pfad.read_bytes()
    findings = []
    if b"\r\n" in roh:
        findings.append((0, "Windows-Zeilenenden (CRLF)"))
    text = roh.decode("utf-8", errors="replace")
    if text and not text.endswith("\n"):
        findings.append((len(text.splitlines()), "keine Schlusszeile am Dateiende"))

    leer = 0
    for nr, zeile in enumerate(text.splitlines(), 1):
        if "\t" in zeile:
            findings.append((nr, "Tabulator statt Leerzeichen"))
        if zeile != zeile.rstrip():
            findings.append((nr, "Leerzeichen am Zeilenende"))
        if len(zeile) > MAX_LEN:
            findings.append((nr, f"Zeile ist {len(zeile)} Zeichen lang, erlaubt sind {MAX_LEN}"))
        leer = leer + 1 if not zeile.strip() else 0
        if leer == 2:
            findings.append((nr, "mehr als eine Leerzeile hintereinander"))
    return findings


def behebe(pfad):
    text = pfad.read_bytes().decode("utf-8", errors="replace").replace("\r\n", "\n")
    raus, leer = [], 0
    for zeile in text.split("\n"):
        zeile = zeile.replace("\t", "    ").rstrip()
        leer = leer + 1 if not zeile.strip() else 0
        if leer > 1:
            continue
        raus.append(zeile)
    neu = "\n".join(raus).rstrip("\n") + "\n"
    if neu != text:
        pfad.write_text(neu, encoding="utf-8")
        return True
    return False


def main(argv):
    fix = "--fix" in argv
    if not WURZEL.is_dir():
        print(f"FEHL  {WURZEL} nicht gefunden", file=sys.stderr)
        return 2

    dateien = sorted(WURZEL.rglob("*.java"))
    if fix:
        geaendert = [f for f in dateien if behebe(f)]
        print(f"{len(geaendert)} Datei(en) formatiert."
              + (" " + ", ".join(f.name for f in geaendert) if geaendert else ""))
        print("Zeilenlaenge wird NICHT automatisch behoben -- Umbruch ist eine "
              "inhaltliche Entscheidung.")

    gesamt = 0
    for f in dateien:
        for nr, was in pruefe(f):
            print(f"FEHL  {f.relative_to(WURZEL.parent)}:{nr}  {was}")
            gesamt += 1

    print(f"{len(dateien)} Dateien geprueft, {gesamt} Verstoesse")
    return 1 if gesamt else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
