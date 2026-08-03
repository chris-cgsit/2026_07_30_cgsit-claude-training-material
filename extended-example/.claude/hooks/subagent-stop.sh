#!/usr/bin/env bash
#
# SubagentStop-Hook. Steht ohne Matcher in .claude/settings.json und feuert
# deshalb fuer JEDEN Subagenten -- das ist der Unterschied zum Start-Hook.
#
# In echt wuerde hier aufgeraeumt: Verbindung schliessen, Container stoppen,
# temporaere Dateien loeschen.
#
# Fail open: jeder unerwartete Zustand endet mit Exit 0.
set -uo pipefail
LOG="${CLAUDE_PROJECT_DIR:-.}/data/lifecycle.log"
printf '%s  STOP   %s\n' "$(date -u '+%Y-%m-%dT%H:%M:%SZ')" "${1:-unbekannt}" \
    >> "$LOG" 2>/dev/null || true
exit 0
