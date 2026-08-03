"""Rendering of check results."""

from __future__ import annotations

import json

from rules import ERROR, Finding


def render_text(findings: list[Finding], session_count: int, room_count: int) -> str:
    lines = [
        f"checked {session_count} sessions in {room_count} rooms",
        "",
    ]
    if not findings:
        lines.append("no conflicts found")
        return "\n".join(lines)

    current_rule = None
    for finding in findings:
        if finding.rule != current_rule:
            current_rule = finding.rule
            lines.append(f"[{finding.severity.upper()}] {finding.rule}")
        lines.append(f"  - {finding.message}")

    errors = sum(1 for f in findings if f.severity == ERROR)
    warnings = len(findings) - errors
    lines.append("")
    lines.append(f"{errors} error(s), {warnings} warning(s)")
    return "\n".join(lines)


def render_json(findings: list[Finding], session_count: int, room_count: int) -> str:
    payload = {
        "sessions": session_count,
        "rooms": room_count,
        "errors": sum(1 for f in findings if f.severity == ERROR),
        "warnings": sum(1 for f in findings if f.severity != ERROR),
        "findings": [f.as_dict() for f in findings],
    }
    return json.dumps(payload, indent=2, ensure_ascii=False)
