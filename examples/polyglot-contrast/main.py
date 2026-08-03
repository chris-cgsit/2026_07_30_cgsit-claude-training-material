#!/usr/bin/env python3
"""CLI entry point of the room and schedule conflict checker.

    python3 main.py beispiel.json
    python3 main.py beispiel.json --format json
    python3 main.py beispiel.json --only room-double-booking
"""

from __future__ import annotations

import argparse
import sys
from pathlib import Path

from model import Schedule, ScheduleError
from report import render_json, render_text
from rules import ERROR, RULE_IDS, check

EXIT_OK = 0
EXIT_CONFLICTS = 1
EXIT_BAD_INPUT = 2


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        prog="schedule-check",
        description="Finds conflicts in a course schedule (rooms, trainers, capacity).",
    )
    parser.add_argument(
        "schedule",
        type=Path,
        nargs="?",
        help="JSON file with rooms and sessions",
    )
    parser.add_argument(
        "--format",
        choices=("text", "json"),
        default="text",
        help="output format (default: text)",
    )
    parser.add_argument(
        "--only",
        metavar="RULE",
        help="report only findings of this rule",
    )
    parser.add_argument(
        "--list-rules",
        action="store_true",
        help="print the available rule names and exit",
    )
    parser.add_argument(
        "--strict",
        action="store_true",
        help="treat warnings as errors for the exit code",
    )
    return parser


def main(argv: list[str] | None = None) -> int:
    args = build_parser().parse_args(argv)

    if args.list_rules:
        print("\n".join(sorted(RULE_IDS)))
        return EXIT_OK

    if args.schedule is None:
        print("error: no schedule file given", file=sys.stderr)
        return EXIT_BAD_INPUT

    try:
        schedule = Schedule.load(args.schedule)
    except ScheduleError as exc:
        print(f"error: {exc}", file=sys.stderr)
        return EXIT_BAD_INPUT

    findings = check(schedule, only=args.only)

    if args.format == "json":
        print(render_json(findings, len(schedule.sessions), len(schedule.rooms)))
    else:
        print(render_text(findings, len(schedule.sessions), len(schedule.rooms)))

    if any(f.severity == ERROR for f in findings):
        return EXIT_CONFLICTS
    if args.strict and findings:
        return EXIT_CONFLICTS
    return EXIT_OK


if __name__ == "__main__":
    sys.exit(main())
