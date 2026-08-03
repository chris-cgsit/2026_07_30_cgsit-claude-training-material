#!/usr/bin/env bash
#
# PreToolUse-Hook des Subagenten db-reader.
#
# Der Agent darf Bash benutzen -- aber nur lesend. Das Werkzeug ist erlaubt,
# die Verwendung eingeschraenkt. Genau das kann eine Permission-Regel nicht:
# sie kennt den Befehl, aber nicht seine Bedeutung.
#
# Vertrag: Hook-Eingabe als JSON auf stdin, Exit-Code 2 blockiert den Aufruf,
# die Meldung auf stderr sieht der Agent.
set -uo pipefail

EINGABE="$(cat 2>/dev/null || true)"

if command -v jq >/dev/null 2>&1; then
    BEFEHL="$(printf '%s' "$EINGABE" | jq -r '.tool_input.command // empty' 2>/dev/null || true)"
else
    # Ohne jq grob herausziehen. Lieber ungenau als gar nicht.
    BEFEHL="$(printf '%s' "$EINGABE" \
              | tr ',' '\n' \
              | grep -m1 '"command"' \
              | sed 's/.*"command"[[:space:]]*:[[:space:]]*"//; s/".*//' 2>/dev/null || true)"
fi

# Kein Befehl erkennbar: durchlassen. Ein Hook, der wegen seiner eigenen
# Unsicherheit blockiert, haelt irgendwann alles an.
[ -z "$BEFEHL" ] && exit 0

if printf '%s' "$BEFEHL" \
   | grep -iqE '\b(INSERT|UPDATE|DELETE|DROP|CREATE|ALTER|TRUNCATE|REPLACE)\b'; then
    echo "Blockiert: nur lesende Abfragen erlaubt. Gefunden: schreibendes SQL." >&2
    exit 2
fi

exit 0
