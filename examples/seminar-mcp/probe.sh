#!/usr/bin/env bash
# Ruft den MCP-Server direkt auf — ohne Claude Code, ohne Client, ohne Konfiguration.
#
# Wozu: Wenn im Kurs "/mcp zeigt meinen Server nicht" auftritt, ist die erste Frage
# immer dieselbe — liegt es am Server oder am Client? Dieses Skript beantwortet das,
# indem es genau das tut, was ein Client tut: JSON-RPC über stdin/stdout.
#
#   ./probe.sh                                   # Handshake + Tool-Liste
#   ./probe.sh project_facts                     # Tool ohne Argumente
#   ./probe.sh free_seats '{"mandant":"cgs","seminarId":1}'
#   ./probe.sh tenant_isolation_audit '{"mandantA":"cgs","mandantB":"akademie"}'
set -euo pipefail

JAR="$(dirname "$0")/target/quarkus-app/quarkus-run.jar"
[ -f "$JAR" ] || { echo "Nicht gebaut. Erst: mvn package" >&2; exit 1; }

TOOL="${1:-}"
ARGS="${2:-{\}}"

{
  echo '{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2024-11-05","capabilities":{},"clientInfo":{"name":"probe.sh","version":"1"}}}'
  echo '{"jsonrpc":"2.0","method":"notifications/initialized"}'
  if [ -z "$TOOL" ]; then
    echo '{"jsonrpc":"2.0","id":2,"method":"tools/list"}'
  else
    printf '{"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"%s","arguments":%s}}\n' "$TOOL" "$ARGS"
  fi
  sleep 8
} | java -jar "$JAR" 2>/dev/null | python3 -c '
import json, sys
for line in sys.stdin:
    line = line.strip()
    if not line:
        continue
    try:
        msg = json.loads(line)
    except json.JSONDecodeError:
        print("NICHT-JSON auf stdout (das bricht jeden Client):", line[:160])
        continue
    if msg.get("id") != 2:
        continue
    if "error" in msg:
        print("Fehler:", json.dumps(msg["error"], ensure_ascii=False, indent=2))
    elif "tools" in msg.get("result", {}):
        for t in msg["result"]["tools"]:
            args = ", ".join(t["inputSchema"].get("properties", {}))
            print(t["name"] + "(" + args + ")")
    else:
        for block in msg["result"].get("content", []):
            text = block.get("text", "")
            try:
                print(json.dumps(json.loads(text), ensure_ascii=False, indent=2))
            except json.JSONDecodeError:
                print(text)
'
