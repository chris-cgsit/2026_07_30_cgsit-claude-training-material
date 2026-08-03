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
# data/ ist nicht versioniert (nur das Log liegt darin, und das ist ignoriert).
# In einem frischen Klon fehlt das Verzeichnis deshalb -- ohne mkdir scheitert die
# Umleitung, und zwar BEVOR das 2>/dev/null unten greifen kann.
mkdir -p "$(dirname "$LOG")" 2>/dev/null || true
printf '%s  START  %s\n' "$(date -u '+%Y-%m-%dT%H:%M:%SZ')" "${1:-db-reader}" \
    >> "$LOG" 2>/dev/null || true
exit 0
