"""Conflict rules applied to a schedule.

Every rule is a function that takes a Schedule and yields Findings.
Adding a rule means writing a function and listing it in ALL_RULES.
"""

from __future__ import annotations

from dataclasses import dataclass
from itertools import combinations

from model import Schedule, Session, format_time

ERROR = "error"
WARNING = "warning"


@dataclass(frozen=True)
class Finding:
    rule: str
    severity: str
    message: str
    sessions: tuple[str, ...]

    def as_dict(self) -> dict:
        return {
            "rule": self.rule,
            "severity": self.severity,
            "message": self.message,
            "sessions": list(self.sessions),
        }


def room_double_booking(schedule: Schedule):
    for left, right in combinations(schedule.sessions, 2):
        if left.room == right.room and left.overlaps(right):
            yield Finding("room-double-booking", ERROR,
                          f"room {left.room!r} is booked twice on {left.day}: "
                          f"{left.title!r} ({format_time(left.start)}-{format_time(left.end)}) and "
                          f"{right.title!r} ({format_time(right.start)}-{format_time(right.end)})",
                          (left.id, right.id))


def trainer_double_booking(schedule: Schedule):
    for left, right in combinations(schedule.sessions, 2):
        if left.trainer == right.trainer and left.overlaps(right):
            yield Finding("trainer-double-booking", ERROR,
                          f"trainer {left.trainer!r} is booked twice on {left.day}: "
                          f"{left.title!r} and {right.title!r}",
                          (left.id, right.id))


def unknown_room(schedule: Schedule):
    for session in schedule.sessions:
        if session.room not in schedule.rooms:
            yield Finding("unknown-room", ERROR,
                          f"{session.title!r} uses room {session.room!r}, which is not defined",
                          (session.id,))


def capacity_exceeded(schedule: Schedule):
    for session, room in schedule.placed_sessions():
        if session.participants > room.capacity:
            yield Finding("capacity-exceeded", ERROR,
                          f"{session.title!r} has {session.participants} participants "
                          f"but room {room.name!r} seats {room.capacity}",
                          (session.id,))


def outside_opening_hours(schedule: Schedule):
    for session, room in schedule.placed_sessions():
        if session.start < room.opens or session.end > room.closes:
            yield Finding("outside-opening-hours", ERROR,
                          f"{session.title!r} runs {session.slot} but room {room.name!r} "
                          f"is only open {format_time(room.opens)}-{format_time(room.closes)}",
                          (session.id,))


def missing_equipment(schedule: Schedule):
    for session, room in schedule.placed_sessions():
        missing = sorted(session.requires - room.equipment)
        if missing:
            yield Finding("missing-equipment", WARNING,
                          f"{session.title!r} needs {', '.join(missing)}, "
                          f"which room {room.name!r} does not have",
                          (session.id,))


def tight_turnaround(schedule: Schedule):
    """A trainer should get at least 15 minutes between two sessions."""
    by_trainer: dict[tuple[str, str], list[Session]] = {}
    for session in schedule.sessions:
        by_trainer.setdefault((session.trainer, session.day), []).append(session)

    for (trainer, day), sessions in by_trainer.items():
        ordered = sorted(sessions, key=lambda s: s.start)
        for earlier, later in zip(ordered, ordered[1:]):
            gap = later.start - earlier.end
            if 0 <= gap < 15:
                yield Finding("tight-turnaround", WARNING,
                              f"trainer {trainer!r} has only {gap} min between "
                              f"{earlier.title!r} and {later.title!r} on {day}",
                              (earlier.id, later.id))


ALL_RULES = (
    unknown_room,
    room_double_booking,
    trainer_double_booking,
    capacity_exceeded,
    outside_opening_hours,
    missing_equipment,
    tight_turnaround,
)

#: Rule ids as they appear in the output and in --only.
RULE_IDS = (
    "unknown-room",
    "room-double-booking",
    "trainer-double-booking",
    "capacity-exceeded",
    "outside-opening-hours",
    "missing-equipment",
    "tight-turnaround",
)


def check(schedule: Schedule, only: str | None = None) -> list[Finding]:
    findings = [f for rule in ALL_RULES for f in rule(schedule)
                if only is None or f.rule == only]
    findings.sort(key=lambda f: (f.severity != ERROR, f.rule, f.sessions))
    return findings
