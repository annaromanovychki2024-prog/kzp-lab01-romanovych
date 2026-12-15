"""Командний інтерфейс."""
import argparse
import sys
from pathlib import Path
from .errors import DataError
from .loader import load_matches
from .reporting import write_report

def main(argv: list[str] | None = None) -> int:
    """Запускає завантаження, аналіз і запис звіту."""
    parser = argparse.ArgumentParser(description="Звіт спортивної ліги")
    parser.add_argument("input", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--round", dest="selected_round", type=int, default=3)
    args = parser.parse_args(argv)
    try:
        matches = load_matches(args.input)
        write_report(matches, args.output, args.selected_round)
    except (DataError, OSError, ValueError) as error:
        print(f"Помилка: {error}", file=sys.stderr)
        return 1
    print(f"Звіт записано: {args.output}")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
