#!/usr/bin/env bash
#
# Statische Pruefung des Uebungsprojekts. Laeuft ohne Netz.
#
# Geprueft wird die Bauform der Konfiguration und dass das Projekt baut --
# nicht, ob ein Skill im Gespraech zieht. Das kann nur ein Mensch beobachten;
# wie, steht in README.md.
set -uo pipefail
cd "$(dirname "$0")"

fehl=0
ok()  { printf 'OK    %s\n' "$1"; }
nok() { printf 'FEHL  %s\n' "$1"; fehl=1; }

echo "=== 1. Werkzeuge ==="
command -v java >/dev/null && ok "java ($(java -version 2>&1 | head -1 | cut -d'"' -f2))" || nok "java fehlt"
command -v mvn  >/dev/null && ok "mvn"  || nok "mvn fehlt"
command -v python3 >/dev/null && ok "python3" || nok "python3 fehlt"

echo
echo "=== 2. Skills und Subagenten ==="
python3 - <<'PY'
import re, sys
from pathlib import Path

SKILL_FELDER = {"name","description","when_to_use","argument-hint","arguments",
    "disable-model-invocation","user-invocable","allowed-tools","disallowed-tools",
    "model","effort","context","agent","background","hooks","paths","shell"}
AGENT_FELDER = {"name","description","tools","disallowedTools","model","permissionMode",
    "maxTurns","skills","mcpServers","hooks","memory","background","effort","isolation",
    "color","initialPrompt"}
KAPUTT = "helper"

def felder(text):
    m = re.match(r"^---\n(.*?)\n---\n", text, re.DOTALL)
    if not m: return None, ""
    out = set()
    for z in m.group(1).splitlines():
        if re.match(r"^\s", z) or z.strip().startswith("-") or not z.strip() or ":" not in z:
            continue
        out.add(z.split(":",1)[0].strip())
    return out, text[m.end():]

fehl = 0
for d in sorted(p for p in Path(".claude/skills").iterdir() if p.is_dir()):
    md = d/"SKILL.md"
    if not md.exists(): print(f"FEHL  {d.name}: SKILL.md fehlt"); fehl=1; continue
    f, rumpf = felder(md.read_text())
    if f is None: print(f"FEHL  {d.name}: kein Frontmatter"); fehl=1; continue
    unb = f - SKILL_FELDER
    if unb: print(f"FEHL  {d.name}: unbekannte Felder {sorted(unb)}"); fehl=1
    if "description" not in f: print(f"FEHL  {d.name}: description fehlt"); fehl=1
    if len(rumpf.splitlines()) > 500: print(f"FEHL  {d.name}: Rumpf ueber 500 Zeilen"); fehl=1
    if d.name != KAPUTT and re.search(r"\]\([^)]*\\[^)]*\)", rumpf):
        print(f"FEHL  {d.name}: Windows-Pfad in einem Verweis"); fehl=1
    print(f"OK    skill {d.name}" + ("  (absichtlich fehlerhaft, ausgenommen)" if d.name==KAPUTT else ""))

namen = {}
for f_ in sorted(Path(".claude/agents").glob("*.md")):
    f, _ = felder(f_.read_text())
    if f is None: print(f"FEHL  {f_.name}: kein Frontmatter"); fehl=1; continue
    unb = f - AGENT_FELDER
    if unb: print(f"FEHL  {f_.name}: unbekannte Felder {sorted(unb)}"); fehl=1
    for pflicht in ("name","description"):
        if pflicht not in f: print(f"FEHL  {f_.name}: {pflicht} fehlt"); fehl=1
    print(f"OK    agent {f_.name}")
sys.exit(fehl)
PY
[ $? -ne 0 ] && fehl=1

echo
echo "=== 3. Hooks ausfuehrbar ==="
for s in .claude/agents/scripts/*.sh .claude/hooks/*.sh tools/*.py; do
    [ -x "$s" ] && ok "$s" || nok "$s ist nicht ausfuehrbar (chmod +x)"
done

echo
echo "=== 4. Das Gate des db-reader blockt wirklich ==="
V=.claude/agents/scripts/validate-readonly-request.sh
echo '{"tool_input":{"command":"curl -s localhost:8080/seminars"}}' | "$V" >/dev/null 2>&1
[ $? -eq 0 ] && ok "GET wird durchgelassen"  || nok "GET wird geblockt -- Gate zu scharf"
echo '{"tool_input":{"command":"curl -X POST localhost:8080/bookings"}}' | "$V" >/dev/null 2>&1
[ $? -eq 2 ] && ok "POST wird geblockt (Exit 2)" || nok "POST wird NICHT geblockt"
echo '{}' | "$V" >/dev/null 2>&1
[ $? -eq 0 ] && ok "leere Eingabe laesst durch (fail open)" || nok "nicht fail open"

echo
echo "=== 5. settings.json ==="
python3 -m json.tool .claude/settings.json >/dev/null 2>&1 && ok "parst" || nok "parst nicht"
grep -q '"Bash(python3 tools/' .claude/settings.json \
    && nok "Projekt-allow deckt die Skill-Skripte -- der allowed-tools-Effekt ist damit unsichtbar" \
    || ok "kein Projekt-allow fuer die Skill-Skripte"

echo
echo "=== 6. Absichtliche Fehler noch vorhanden ==="
grep -q "^description: Helps with code" .claude/skills/helper/SKILL.md \
    && ok "helper: vage Beschreibung noch da" || nok "helper wurde repariert -- Uebungsmaterial weg"
[ -f .claude/skills/helper/docs/actual.md ] \
    && ok "helper: dreistufige Verweiskette noch da" || nok "Verweiskette abgeflacht"

echo
echo "=== 7. Gates gegen den echten Code ==="
python3 tools/check-conventions.py >/dev/null 2>&1
[ $? -eq 1 ] && ok "check-conventions meldet Verstoesse (Uebungsmaterial vorhanden)" \
             || nok "check-conventions meldet nichts -- die zwei Methoden ohne Mandant wurden repariert"
python3 tools/check-format.py >/dev/null 2>&1
[ $? -eq 0 ] && ok "check-format ist gruen (so soll die Ausgangslage sein)" \
             || nok "check-format meldet Verstoesse -- die Ausgangslage soll sauber sein, damit das Gate nur bei EIGENEN Aenderungen rot wird"

echo
echo "=== 8. Das Projekt baut (offline) ==="
if mvn -o -q test >/tmp/verify-mvn.log 2>&1; then
    ok "mvn -o test gruen"
else
    nok "mvn -o test rot -- siehe /tmp/verify-mvn.log"
fi

echo
if [ $fehl -eq 0 ]; then
    echo "Alle Pruefungen bestanden."
    echo "Was sich nur im Gespraech beobachten laesst, steht in README.md."
else
    echo "Mindestens eine Pruefung ist fehlgeschlagen."
fi
exit $fehl
