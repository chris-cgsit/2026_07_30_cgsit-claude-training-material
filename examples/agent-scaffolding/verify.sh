#!/usr/bin/env bash
#
# Statische Pruefung des Scaffoldings. Laeuft ohne Netz und ohne Claude Code.
#
# Geprueft wird die Bauform der Skills -- nicht, ob sie im Gespraech ziehen.
# Das kann nur ein Mensch beobachten; wie, steht in README.md.
#
set -uo pipefail
cd "$(dirname "$0")"

fehl=0
ok()   { printf 'OK    %s\n' "$1"; }
fehl() { printf 'FEHL  %s\n' "$1"; fehl=1; }

echo "=== 1. Werkzeuge ==="
if command -v python3 >/dev/null 2>&1; then
    ok "python3 vorhanden ($(python3 --version 2>&1))"
else
    fehl "python3 fehlt -- die Skript-Skills sind nicht lauffaehig"
fi

echo
echo "=== 2. Skill-Bauform ==="
python3 - <<'PY'
import re
import sys
from pathlib import Path

# Die dokumentierten Frontmatter-Felder, Stand Claude Code 2.1.220.
# Quelle: docs/recherche/skills-frontmatter.md, Abschnitt 1.
ERLAUBT = {
    "name", "description", "when_to_use", "argument-hint", "arguments",
    "disable-model-invocation", "user-invocable", "allowed-tools",
    "disallowed-tools", "model", "effort", "context", "agent", "background",
    "hooks", "paths", "shell",
}

# Dieser Skill ist absichtlich fehlerhaft und wird anders geprueft (Abschnitt 4).
KAPUTT = "helper"

fehl = 0
skills = sorted(p for p in Path(".claude/skills").iterdir() if p.is_dir())
if not skills:
    print("FEHL  keine Skills gefunden")
    sys.exit(1)

for d in skills:
    md = d / "SKILL.md"
    if not md.exists():
        print(f"FEHL  {d.name}: SKILL.md fehlt")
        fehl = 1
        continue

    text = md.read_text(encoding="utf-8")
    m = re.match(r"^---\n(.*?)\n---\n", text, re.DOTALL)
    if not m:
        print(f"FEHL  {d.name}: kein Frontmatter zwischen --- Zeilen")
        fehl = 1
        continue

    felder = set()
    for zeile in m.group(1).splitlines():
        if re.match(r"^\s", zeile) or zeile.strip().startswith("-") or not zeile.strip():
            continue                      # Fortsetzungszeile einer Liste
        if ":" not in zeile:
            continue
        felder.add(zeile.split(":", 1)[0].strip())

    unbekannt = felder - ERLAUBT
    if unbekannt:
        print(f"FEHL  {d.name}: unbekannte Frontmatter-Felder {sorted(unbekannt)}")
        fehl = 1
    if "description" not in felder:
        print(f"FEHL  {d.name}: description fehlt")
        fehl = 1

    rumpf = text[m.end():]
    if len(rumpf.splitlines()) > 500:
        print(f"FEHL  {d.name}: Rumpf ueber 500 Zeilen")
        fehl = 1

    # Verweise: muessen existieren und genau eine Ebene tief sein.
    verweise = re.findall(r"\[[^\]]+\]\(([^)]+)\)", rumpf)
    for v in verweise:
        if v.startswith(("http://", "https://", "#")):
            continue
        ziel = d / v.replace("\\", "/")
        if not ziel.exists():
            print(f"FEHL  {d.name}: Verweis {v} zeigt ins Leere")
            fehl = 1
            continue
        if d.name == KAPUTT:
            continue
        weiter = re.findall(r"\[[^\]]+\]\(([^)]+)\)",
                            ziel.read_text(encoding="utf-8"))
        tief = [w for w in weiter if not w.startswith(("http://", "https://", "#"))]
        if tief:
            print(f"FEHL  {d.name}: {v} verweist weiter auf {tief} "
                  f"-- Verweise muessen eine Ebene tief bleiben")
            fehl = 1

    if d.name != KAPUTT and re.search(r"\]\([^)]*\\[^)]*\)", rumpf):
        print(f"FEHL  {d.name}: Windows-Pfad in einem Verweis")
        fehl = 1

    if d.name == KAPUTT:
        print(f"OK    {d.name}: Frontmatter parst -- Verweistiefe und Pfadform sind "
              f"hier ausgenommen, der Skill ist absichtlich fehlerhaft (Abschnitt 4)")
    else:
        print(f"OK    {d.name}: Frontmatter und Verweise in Ordnung")

sys.exit(fehl)
PY
[ $? -ne 0 ] && fehl=1

echo
echo "=== 3. Mitgelieferte Skripte ==="
for s in .claude/skills/counting-endpoints/scripts/count-endpoints.py \
         .claude/skills/checking-conventions/scripts/validate-conventions.py; do
    if [ -x "$s" ]; then ok "$s ist ausfuehrbar"; else fehl "$s ist nicht ausfuehrbar (chmod +x)"; fi
done

python3 .claude/skills/counting-endpoints/scripts/count-endpoints.py src/main/java >/dev/null 2>&1
[ $? -eq 0 ] && ok "count-endpoints.py laeuft (Exit 0)" \
             || fehl "count-endpoints.py laeuft nicht"

python3 .claude/skills/checking-conventions/scripts/validate-conventions.py src/main/java >/dev/null 2>&1
if [ $? -eq 1 ]; then
    ok "validate-conventions.py meldet Verstoesse (Exit 1) -- der Feedback-Loop hat Arbeit"
else
    fehl "validate-conventions.py meldet keine Verstoesse -- das Uebungsmaterial ist weg"
fi

echo
echo "=== 4. Absichtliche Fehler noch vorhanden ==="
# Ohne diese Verstoesse verliert das Scaffolding seinen didaktischen Zweck.
grep -q "double price" src/main/java/at/cgs/seminar/Booking.java \
    && ok "Booking.java: Geldbetrag noch als double" \
    || fehl "Booking.java: der double-Verstoss wurde repariert"
grep -q "System.out" src/main/java/at/cgs/seminar/BookingService.java \
    && ok "BookingService.java: System.out noch vorhanden" \
    || fehl "BookingService.java: der System.out-Verstoss wurde repariert"

H=.claude/skills/helper
grep -q "^description: Helps with code" $H/SKILL.md \
    && ok "helper: vage Beschreibung noch vorhanden" \
    || fehl "helper: die Beschreibung wurde verbessert -- Uebungsmaterial weg"
grep -q 'docs\\overview' $H/SKILL.md \
    && ok "helper: Windows-Pfad noch vorhanden" \
    || fehl "helper: der Windows-Pfad wurde korrigiert"
[ -f $H/docs/actual.md ] \
    && ok "helper: dreistufige Verweiskette noch vorhanden" \
    || fehl "helper: die Verweiskette wurde abgeflacht"
grep -q "TIMEOUT = 47" $H/scripts/check.py \
    && ok "helper: Voodoo-Konstanten noch vorhanden" \
    || fehl "helper: die Konstanten wurden begruendet"

echo
echo "=== 5. Subagenten ==="
python3 - <<'PY'
import re
import sys
from pathlib import Path

# Die dokumentierten Subagent-Frontmatter-Felder, Stand Claude Code 2.1.220.
# Quelle: docs/recherche/subagents.md, Abschnitt 2.
# Achtung: bei Agenten heissen die Werkzeugfelder camelCase (disallowedTools),
# bei Skills kebab-case (disallowed-tools). Das ist eine echte Fehlerquelle.
ERLAUBT = {
    "name", "description", "tools", "disallowedTools", "model", "permissionMode",
    "maxTurns", "skills", "mcpServers", "hooks", "memory", "background", "effort",
    "isolation", "color", "initialPrompt",
}

fehl = 0
verz = Path(".claude/agents")
agenten = sorted(verz.glob("*.md"))
if not agenten:
    print("FEHL  keine Subagenten unter .claude/agents/")
    sys.exit(1)

namen = {}
for f in agenten:
    text = f.read_text(encoding="utf-8")
    m = re.match(r"^---\n(.*?)\n---\n", text, re.DOTALL)
    if not m:
        print(f"FEHL  {f.name}: kein Frontmatter")
        fehl = 1
        continue

    felder = {}
    for zeile in m.group(1).splitlines():
        if re.match(r"^\s", zeile) or zeile.strip().startswith("-") or not zeile.strip():
            continue
        if ":" not in zeile:
            continue
        k, _, v = zeile.partition(":")
        felder[k.strip()] = v.strip()

    unbekannt = set(felder) - ERLAUBT
    if unbekannt:
        print(f"FEHL  {f.name}: unbekannte Felder {sorted(unbekannt)}")
        fehl = 1
    for pflicht in ("name", "description"):
        if pflicht not in felder:
            print(f"FEHL  {f.name}: {pflicht} fehlt (Pflichtfeld)")
            fehl = 1

    name = felder.get("name", "")
    if ":" in name:
        print(f"FEHL  {f.name}: name enthaelt einen Doppelpunkt -- der Agent wird nicht geladen")
        fehl = 1
    if name in namen:
        print(f"FEHL  {f.name}: name '{name}' kollidiert mit {namen[name]}")
        fehl = 1
    namen[name] = f.name

    # Jede in hooks genannte Datei muss existieren und ausfuehrbar sein.
    for pfad in re.findall(r'command:\s*"([^"]+)"', text):
        lokal = pfad.replace("${CLAUDE_PROJECT_DIR}/", "").split(" ")[0]
        p = Path(lokal)
        if not p.exists():
            print(f"FEHL  {f.name}: Hook-Skript {lokal} fehlt")
            fehl = 1
        elif not p.stat().st_mode & 0o111:
            print(f"FEHL  {f.name}: Hook-Skript {lokal} ist nicht ausfuehrbar")
            fehl = 1

    print(f"OK    {f.name}: Frontmatter in Ordnung")

# Vorgeladene Skills muessen existieren -- und duerfen nicht
# disable-model-invocation tragen, sonst ist Vorladen nicht erlaubt.
for f in agenten:
    text = f.read_text(encoding="utf-8")
    m = re.search(r"^skills:\n((?:\s+-\s+\S+\n)+)", text, re.MULTILINE)
    if not m:
        continue
    for s in re.findall(r"-\s+(\S+)", m.group(1)):
        ziel = Path(".claude/skills") / s / "SKILL.md"
        if not ziel.exists():
            print(f"FEHL  {f.name}: vorgeladener Skill '{s}' existiert nicht")
            fehl = 1
        elif "disable-model-invocation: true" in ziel.read_text(encoding="utf-8"):
            print(f"FEHL  {f.name}: '{s}' ist disable-model-invocation "
                  f"und laesst sich nicht vorladen")
            fehl = 1
        else:
            print(f"OK    {f.name}: vorgeladener Skill '{s}' ist vorladbar")

sys.exit(fehl)
PY
[ $? -ne 0 ] && fehl=1

python3 -m json.tool .claude/settings.json >/dev/null 2>&1 \
    && ok ".claude/settings.json parst" \
    || nok ".claude/settings.json parst nicht"

# Die Skript-Skills duerfen NICHT ueber eine Projektregel freigegeben sein --
# das wuerde den beobachtbaren Unterschied bei counting-endpoints zerstoeren.
if grep -q '"permissions"' .claude/settings.json 2>/dev/null; then
    nok ".claude/settings.json enthaelt permissions -- die Freigabe gehoert in allowed-tools"
else
    ok ".claude/settings.json ohne permissions (Freigabe bleibt im Skill)"
fi

python3 data/seminars.py "SELECT count(*) AS n FROM seminars" >/dev/null 2>&1 \
    && ok "data/seminars.py laeuft" \
    || nok "data/seminars.py laeuft nicht"

echo
echo "=== 6. Das Gate des db-reader blockt wirklich ==="
V=.claude/agents/scripts/validate-readonly-query.sh
echo '{"tool_input":{"command":"seminars.py \"SELECT 1\""}}' | "$V" >/dev/null 2>&1
[ $? -eq 0 ] && ok "SELECT wird durchgelassen (Exit 0)" \
             || nok "SELECT wird geblockt -- das Gate ist zu scharf"
echo '{"tool_input":{"command":"seminars.py \"UPDATE seminars SET seats=0\""}}' | "$V" >/dev/null 2>&1
[ $? -eq 2 ] && ok "UPDATE wird geblockt (Exit 2)" \
             || nok "UPDATE wird NICHT geblockt -- das Gate wirkt nicht"
echo '{}' | "$V" >/dev/null 2>&1
[ $? -eq 0 ] && ok "leere Eingabe laesst durch (fail open)" \
             || nok "leere Eingabe blockt -- der Hook ist nicht fail open"

echo
if [ $fehl -eq 0 ]; then
    echo "Alle Pruefungen bestanden."
    echo "Was sich nur im Gespraech beobachten laesst, steht in README.md."
else
    echo "Mindestens eine Pruefung ist fehlgeschlagen."
fi
exit $fehl
