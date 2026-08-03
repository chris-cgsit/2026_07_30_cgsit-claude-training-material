#!/usr/bin/env python3
"""Winziger Query-Wrapper fuer den Subagenten db-reader.

Legt die Datenbank beim ersten Lauf mit Beispieldaten an. Ohne Abhaengigkeiten:
das sqlite3-Modul ist Teil der Standardbibliothek, ein sqlite3-Kommandozeilen-
werkzeug wird nicht gebraucht.

Beachte: price_eur ist TEXT, nicht REAL. Geld gehoert nicht in Gleitkomma --
dieselbe Regel wie im Java-Code dieses Projekts.

Exit-Code 0 = Abfrage lief, 1 = Datenbankfehler, 2 = Aufruffehler.
"""
import sqlite3
import sys
from pathlib import Path

DB = Path(__file__).with_name("seminars.sqlite")

SCHEMA = """
CREATE TABLE seminars (
    id        INTEGER PRIMARY KEY,
    title     TEXT    NOT NULL,
    price_eur TEXT    NOT NULL,
    seats     INTEGER NOT NULL
);
"""

BEISPIELE = [
    (1, "Claude Code Grundlagen", "1450.00", 12),
    (2, "Agentic SDLC in der Praxis", "1890.00", 8),
    (3, "Java 25 fuer Umsteiger", "1290.00", 15),
]


def anlegen(con):
    con.executescript(SCHEMA)
    con.executemany("INSERT INTO seminars VALUES (?, ?, ?, ?)", BEISPIELE)
    con.commit()
    print(f"Datenbank angelegt: {DB.name} mit {len(BEISPIELE)} Seminaren", file=sys.stderr)


def main(argv):
    if len(argv) != 2:
        print('usage: seminars.py "<SQL>"', file=sys.stderr)
        return 2

    neu = not DB.exists()
    try:
        con = sqlite3.connect(DB)
    except sqlite3.Error as e:
        print(f"FEHL  Datenbank nicht erreichbar: {e}", file=sys.stderr)
        return 1

    with con:
        if neu:
            anlegen(con)
        try:
            cur = con.execute(argv[1])
        except sqlite3.Error as e:
            # Fehler hier loesen, nicht an das Modell weiterreichen.
            print(f"FEHL  SQL-Fehler: {e}", file=sys.stderr)
            return 1

        spalten = [d[0] for d in cur.description] if cur.description else []
        zeilen = cur.fetchall()

    if not spalten:
        print("Kein Ergebnis (die Abfrage liefert keine Spalten).")
        return 0

    breiten = [max(len(str(s)), *(len(str(z[i])) for z in zeilen)) if zeilen else len(str(s))
               for i, s in enumerate(spalten)]
    trenn = "  ".join("-" * b for b in breiten)
    print("  ".join(str(s).ljust(b) for s, b in zip(spalten, breiten)))
    print(trenn)
    for z in zeilen:
        print("  ".join(str(w).ljust(b) for w, b in zip(z, breiten)))
    print(f"\n{len(zeilen)} Zeile(n)")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
