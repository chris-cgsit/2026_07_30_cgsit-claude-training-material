#!/usr/bin/env python3
"""Zeigt, welches Permission-Muster welchen Befehl faengt -- und wo es danebengreift.

WICHTIG, bitte auch im Kurs sagen: Dies ist ein **Lehrmodell** der dokumentierten
Regeln, nicht die Implementierung von Claude Code. Es reicht, um die Fallen
sichtbar zu machen; die Wahrheit ist immer Claude Code selbst. Wo die Doku etwas
offen laesst, steht das unten als Kommentar.

Ohne Abhaengigkeiten. Aufruf:

    python3 match.py            alle Faelle
    python3 match.py falle      nur die Faelle, die eine Falle zeigen

Exit-Code 0, wenn jeder Fall das erwartete Ergebnis liefert, sonst 1. Damit ist
die Folientabelle geprueft und nicht behauptet.
"""
import re
import sys

# --- Was Claude Code vor dem Abgleich entfernt --------------------------------
# Feste, nicht konfigurierbare Liste aus der Doku. Beachte: NICHT enthalten sind
# Umgebungs-Runner wie devbox, direnv, npx, docker exec -- genau daraus folgt die
# gefaehrlichste Falle unten.
WRAPPER = ("timeout", "time", "nice", "nohup", "stdbuf", "command", "builtin", "noglob")

# Die Doku nennt "certain known-safe environment variables", ohne die Liste zu
# veroeffentlichen. Wir modellieren eine kleine Auswahl -- fuer die Lehre genuegt,
# DASS es eine solche Liste gibt und dass sie bei allow enger wirkt als bei deny.
BEKANNT_UNBEDENKLICH = ("NODE_ENV", "CI", "LANG", "LC_ALL", "TZ")

# Trennzeichen fuer zusammengesetzte Befehle, wortwoertlich aus der Doku.
TRENNER = re.compile(r"\s*(?:&&|\|\||;|\|&|\||&|\n)\s*")


def teilbefehle(befehl):
    """Zerlegt einen zusammengesetzten Befehl. Jeder Teil muss einzeln passen."""
    return [t.strip() for t in TRENNER.split(befehl) if t.strip()]


def entwrappe(teil, rolle):
    """Entfernt Wrapper und fuehrende Variablenzuweisungen."""
    while True:
        vorher = teil

        # Fuehrende Variablenzuweisung. Eine allow-Regel trifft nicht ueber die
        # Zuweisung einer UNBEKANNTEN Variable hinaus; deny und ask schon.
        m = re.match(r"^([A-Za-z_][A-Za-z0-9_]*)=(\S*)\s+(.*)$", teil)
        if m:
            bekannt = m.group(1) in BEKANNT_UNBEDENKLICH
            if rolle == "allow" and not bekannt:
                return teil          # allow bleibt hier stehen
            teil = m.group(3)

        wort = teil.split(" ", 1)
        if wort[0] in WRAPPER and len(wort) > 1:
            rest = wort[1]
            # Vereinfachung: Wrapper bringen eigene Argumente mit -- 'timeout 30 cmd',
            # 'nice -n 5 cmd', 'stdbuf -o0 cmd'. Wir ueberspringen fuehrende Flags und
            # Zeitangaben, bis der eigentliche Befehl kommt. Die Doku nennt die genaue
            # Argumentbehandlung nicht; fuer die Lehre genuegt diese Annaeherung.
            while True:
                k = rest.split(" ", 1)
                if len(k) < 2:
                    break
                if k[0].startswith("-") or re.fullmatch(r"\d+[smhd]?", k[0]):
                    rest = k[1]
                    continue
                break
            teil = rest
        # Nacktes xargs wird entfernt, xargs MIT Flags nicht.
        elif wort[0] == "xargs" and len(wort) > 1 and not wort[1].startswith("-"):
            teil = wort[1]

        if teil == vorher:
            return teil


def passt(muster, teil):
    """Prueft ein Bash-Muster gegen einen einzelnen Teilbefehl."""
    if muster == "*":
        return True

    # Die Kurzform ':*' am Ende ist gleichbedeutend mit ' *'.
    if muster.endswith(":*"):
        muster = muster[:-2] + " *"

    # Das Leerzeichen vor dem Stern erzwingt eine Wortgrenze:
    #   'ls *'  trifft 'ls -la', NICHT 'lsof'
    #   'ls*'   trifft beide
    teile = muster.split("*")
    rx = ""
    for i, stueck in enumerate(teile):
        if i:
            rx += ".*"
        rx += re.escape(stueck)
    if muster.endswith(" *"):
        # Praefix, dann Leerzeichen oder Ende
        praefix = re.escape(muster[:-2])
        return re.fullmatch(praefix + r"(?: .*)?", teil) is not None
    return re.fullmatch(rx, teil) is not None


def regel_trifft(regel, befehl, rolle):
    """Trifft eine ganze Regel den (womoeglich zusammengesetzten) Befehl?"""
    m = re.fullmatch(r"(\w+)(?:\((.*)\))?", regel)
    if not m:
        return False
    werkzeug, spez = m.group(1), m.group(2)
    if werkzeug != "Bash":
        return False                       # dieses Skript modelliert nur Bash
    if spez is None or spez == "*":
        return True                        # nackter Name trifft alles
    return all(passt(spez, entwrappe(t, rolle)) for t in teilbefehle(befehl))


def entscheide(regeln, befehl):
    """deny, dann ask, dann allow. Der erste Treffer entscheidet."""
    for rolle in ("deny", "ask", "allow"):
        for regel in regeln.get(rolle, []):
            if regel_trifft(regel, befehl, rolle):
                return rolle, regel
    return "fragt nach", "(keine Regel trifft -- Vorgabe ist die Rueckfrage)"


# --- Die Faelle ---------------------------------------------------------------
# Jeder Fall: Regeln, Befehl, erwartetes Ergebnis, und ob er eine Falle zeigt.
REGELN = {
    "allow": ["Bash(ls *)", "Bash(npm test *)", "Bash(git * main)",
              "Bash(devbox run *)", "Bash(aws s3 ls)", "Bash(safe-cmd *)"],
    "ask":   ["Bash(git push *)"],
    "deny":  ["Bash(aws *)", "Bash(rm *)"],
}

FAELLE = [
    ("ls -la",                        "allow", False, "Praefix mit Wortgrenze trifft"),
    ("lsof -i",                       "fragt nach", True,
     "'ls *' trifft NICHT 'lsof' -- das Leerzeichen erzwingt die Wortgrenze"),
    ("timeout 30 npm test -- --watch", "allow", True,
     "Wrapper 'timeout' wird vor dem Abgleich entfernt"),
    ("NODE_ENV=test npm test",        "allow", True,
     "fuehrende Zuweisung einer bekannten Variable wird entfernt"),
    ("FOO=bar rm -rf tmp/",           "deny", True,
     "deny trifft ueber JEDE fuehrende Zuweisung hinweg"),
    ("git push origin main",          "ask", True,
     "ask schlaegt allow -- 'git * main' wuerde passen, wird aber nicht gefragt"),
    ("git merge main",                "allow", False, "ein Stern ueberspannt mehrere Argumente"),
    ("aws s3 ls",                     "deny", True,
     "breites deny schlaegt das engere allow -- deny kennt keine Ausnahmen"),
    ("safe-cmd && other-cmd",         "fragt nach", True,
     "jeder Teilbefehl muss einzeln passen; 'other-cmd' passt auf keine Regel"),
    ("devbox run rm -rf .",           "allow", True,
     "GEFAEHRLICH: Umgebungs-Runner werden NICHT entwrappt, die Regel erlaubt alles danach"),
    ("xargs ls /tmp",                 "allow", True,
     "nacktes xargs wird entfernt"),
    ("xargs -n1 ls /tmp",             "fragt nach", True,
     "xargs MIT Flags gilt als eigener Befehl -- Regeln fuer den inneren greifen nicht"),
]


def main(argv):
    nur_fallen = len(argv) > 1 and argv[1].startswith("fall")

    print("Regeln:")
    for rolle in ("deny", "ask", "allow"):
        print(f"  {rolle:6} {', '.join(REGELN[rolle])}")
    print()
    kopf = f"{'Befehl':34} {'Ergebnis':12} {'erwartet':12} Bemerkung"
    print(kopf)
    print("-" * len(kopf))

    fehl = 0
    for befehl, erwartet, ist_falle, bemerkung in FAELLE:
        if nur_fallen and not ist_falle:
            continue
        ergebnis, _ = entscheide(REGELN, befehl)
        ok = ergebnis == erwartet
        if not ok:
            fehl += 1
        marke = " " if ok else "!"
        print(f"{marke}{befehl:33} {ergebnis:12} {erwartet:12} {bemerkung}")

    print()
    if fehl:
        print(f"{fehl} Fall/Faelle weichen ab -- das Modell stimmt nicht mehr mit der "
              f"Erwartung ueberein.")
    else:
        print("Alle Faelle wie erwartet. Die Folientabelle ist damit belegt.")
    return 1 if fehl else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
