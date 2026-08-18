"""Gera CSV sintético de participantes. Não usa dados reais."""

from __future__ import annotations

from pathlib import Path

ROWS = [
    ("Participante Gerado A", 1958, "FEMALE"),
    ("Participante Gerado B", 1972, "FEMALE"),
    ("Participante Gerado C", 1964, "MALE"),
]


def main() -> None:
    target = Path(__file__).with_name("participants.csv")
    lines = ["displayName,birthYear,sex"]
    lines.extend(f"{name},{year},{sex}" for name, year, sex in ROWS)
    target.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(target)


if __name__ == "__main__":
    main()
