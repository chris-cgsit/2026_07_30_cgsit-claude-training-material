#!/usr/bin/env bash
# PostToolUse-Hook: meldet System.out in geaenderten Java-Dateien.
# Eingabe: Hook-JSON auf stdin. Ausgabe: Hook-JSON auf stdout (nur im Fundfall).
set -uo pipefail

input=$(cat)
file=$(jq -r '.tool_response.filePath // .tool_input.file_path // empty' <<<"$input")

# Nur Java-Quellen, nur existierende Dateien.
case "$file" in
  *.java) ;;
  *) exit 0 ;;
esac
[ -f "$file" ] || exit 0

# Treffer sammeln; reine Kommentarzeilen (// oder Javadoc *) ignorieren.
hits=$(grep -nE 'System\.out\.' "$file" | grep -vE '^[0-9]+:[[:space:]]*(//|\*)' || true)
[ -n "$hits" ] || exit 0

jq -n --arg file "$file" --arg hits "$hits" '
  {
    decision: "block",
    reason: ("System.out in \($file) gefunden:\n\($hits)\n\n" +
             "Projektkonvention: kein direktes Schreiben auf die Konsole. " +
             "Ersetze die Aufrufe durch einen Logger (JBoss Logging: " +
             "org.jboss.logging.Logger, in Quarkus bereits vorhanden) und melde die Korrektur."),
    systemMessage: ("Hook: System.out in \($file) — Korrektur angefordert.")
  }'
