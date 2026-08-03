"""Data model and JSON loading for the schedule checker."""

from __future__ import annotations

import json
from dataclasses import dataclass, field
from pathlib import Path


class ScheduleError(Exception):
    """Raised when the input file cannot be understood at all."""


def parse_time(value: str, where: str) -> int:
    """Turn 'HH:MM' into minutes since midnight."""
    try:
        hours, minutes = value.split(":")
        total = int(hours) * 60 + int(minutes)
    except (ValueError, AttributeError) as exc:
        raise ScheduleError(f"{where}: invalid time {value!r}") from exc
    if not 0 <= total <= 24 * 60:
        raise ScheduleError(f"{where}: time out of range {value!r}")
    return total


def format_time(minutes: int) -> str:
    return f"{minutes // 60:02d}:{minutes % 60:02d}"


@dataclass(frozen=True)
class Room:
    name: str
    capacity: int
    opens: int
    closes: int
    equipment: frozenset[str]

    @staticmethod
    def from_json(raw: dict) -> "Room":
        name = raw.get("name")
        if not name:
            raise ScheduleError("room without a name")
        where = f"room {name}"
        return Room(
            name=name,
            capacity=int(raw.get("capacity", 0)),
            opens=parse_time(raw.get("opens", "00:00"), where),
            closes=parse_time(raw.get("closes", "24:00"), where),
            equipment=frozenset(raw.get("equipment", [])),
        )


@dataclass(frozen=True)
class Session:
    id: str
    title: str
    day: str
    room: str
    trainer: str
    participants: int
    start: int
    end: int
    requires: frozenset[str] = field(default=frozenset())

    @staticmethod
    def from_json(raw: dict) -> "Session":
        ident = raw.get("id") or raw.get("title") or "<unnamed>"
        where = f"session {ident}"
        for key in ("day", "room", "trainer", "start", "end"):
            if key not in raw:
                raise ScheduleError(f"{where}: missing field {key!r}")
        start = parse_time(raw["start"], where)
        end = parse_time(raw["end"], where)
        if end <= start:
            raise ScheduleError(f"{where}: ends before it starts")
        return Session(
            id=str(ident),
            title=raw.get("title", str(ident)),
            day=str(raw["day"]),
            room=str(raw["room"]),
            trainer=str(raw["trainer"]),
            participants=int(raw.get("participants", 0)),
            start=start,
            end=end,
            requires=frozenset(raw.get("requires", [])),
        )

    @property
    def slot(self) -> str:
        return f"{self.day} {format_time(self.start)}-{format_time(self.end)}"

    def overlaps(self, other: "Session") -> bool:
        if self.day != other.day:
            return False
        return self.start < other.end and other.start < self.end


@dataclass(frozen=True)
class Schedule:
    rooms: dict[str, Room]
    sessions: list[Session]

    def placed_sessions(self):
        """All sessions whose room actually exists, paired with that room."""
        for session in self.sessions:
            room = self.rooms.get(session.room)
            if room is not None:
                yield session, room

    @staticmethod
    def load(path: Path) -> "Schedule":
        try:
            raw = json.loads(path.read_text(encoding="utf-8"))
        except FileNotFoundError as exc:
            raise ScheduleError(f"file not found: {path}") from exc
        except json.JSONDecodeError as exc:
            raise ScheduleError(f"{path}: invalid JSON ({exc})") from exc

        if not isinstance(raw, dict):
            raise ScheduleError(f"{path}: expected a JSON object at the top level")

        rooms = {}
        for entry in raw.get("rooms", []):
            room = Room.from_json(entry)
            if room.name in rooms:
                raise ScheduleError(f"duplicate room {room.name!r}")
            rooms[room.name] = room

        sessions = [Session.from_json(entry) for entry in raw.get("sessions", [])]
        if not sessions:
            raise ScheduleError(f"{path}: no sessions to check")

        return Schedule(rooms=rooms, sessions=sessions)
