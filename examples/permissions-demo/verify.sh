#!/usr/bin/env bash
#
# Statische Pruefung des Permissions-Demos. Ohne Netz, ohne Claude Code.
#
# Was hier NICHT geprueft wird: ob Claude Code die Regeln tatsaechlich so anwendet.
# Das entscheidet Claude Code, nicht dieses Skript -- siehe README.md.
set -uo pipefail
cd "$(dirname "$0")"

fehl=0
ok()  { printf 'OK    %s\n' "$1"; }
nok() { printf 'FEHL  %s\n' "$1"; fehl=1; }

echo "=== 1. Settings ==="
python3 -m json.tool .claude/settings.json >/dev/null 2>&1 \
    && ok ".claude/settings.json parst" || nok ".claude/settings.json parst nicht"

for r in "Read(./secrets/**)" "Edit(./protected/**)" "Bash(curl *)"; do
    grep -qF "$r" .claude/settings.json && ok "deny-Regel vorhanden: $r" \
                                        || nok "deny-Regel fehlt: $r"
done

echo
echo "=== 2. Material, gegen das die Regeln greifen ==="
[ -f secrets/api-key.txt ]   && ok "secrets/api-key.txt vorhanden" || nok "secrets/api-key.txt fehlt"
[ -f protected/notes.md ]    && ok "protected/notes.md vorhanden"  || nok "protected/notes.md fehlt"
grep -q "KEIN ECHTER SCHLUESSEL" secrets/api-key.txt \
    && ok "die Beispieldatei ist als Attrappe gekennzeichnet" \
    || nok "die Beispieldatei ist NICHT als Attrappe gekennzeichnet"

echo
echo "=== 3. Das Muster-Modell ==="
python3 match.py >/dev/null 2>&1 \
    && ok "match.py: alle Faelle wie erwartet (Exit 0)" \
    || nok "match.py: mindestens ein Fall weicht ab -- Folientabelle pruefen"
n=$(python3 match.py falle 2>/dev/null | grep -cE "^[ !]\S")
[ "$n" -ge 9 ] && ok "$n Fallen-Faelle abgedeckt" || nok "nur $n Fallen-Faelle"

echo
if [ $fehl -eq 0 ]; then
    echo "Alle statischen Pruefungen bestanden."
else
    echo "Mindestens eine Pruefung ist fehlgeschlagen."
fi
exit $fehl
