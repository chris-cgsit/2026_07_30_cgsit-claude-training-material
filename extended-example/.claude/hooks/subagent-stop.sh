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
# data/ ist nicht versioniert (nur das Log liegt darin, und das ist ignoriert).
# In einem frischen Klon fehlt das Verzeichnis deshalb -- ohne mkdir scheitert die
# Umleitung, und zwar BEVOR das 2>/dev/null unten greifen kann.
mkdir -p "$(dirname "$LOG")" 2>/dev/null || true
printf '%s  STOP   %s\n' "$(date -u '+%Y-%m-%dT%H:%M:%SZ')" "${1:-unbekannt}" \
    >> "$LOG" 2>/dev/null || true
exit 0
