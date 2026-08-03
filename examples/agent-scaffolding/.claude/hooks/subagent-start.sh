#!/usr/bin/env bash
#
# SubagentStart-Hook. Steht in .claude/settings.json mit Matcher auf db-reader.
#
# Didaktischer Zweck: sichtbar machen, dass ein Lebenszyklus-Ereignis wirklich
# feuert. In echt wuerde hier eine Datenbankverbindung aufgebaut oder ein
# Testcontainer gestartet.
#
# Fail open: jeder unerwartete Zustand endet mit Exit 0.
set -uo pipefail
LOG="${CLAUDE_PROJECT_DIR:-.}/data/lifecycle.log"
printf '%s  START  %s\n' "$(date -u '+%Y-%m-%dT%H:%M:%SZ')" "${1:-db-reader}" \
    >> "$LOG" 2>/dev/null || true
exit 0
