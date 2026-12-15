"""Командний інтерфейс застосунку."""

import argparse
import sys
from pathlib import Path

from .analysis import build_summary
from .errors import DataError
from .loader import load_records
from .reporting import format_report, write_report


def main() -> int:
    """Запускає обробку CSV та повертає код завершення."""
    parser = argparse.ArgumentParser(description="Формування звіту спортивної ліги з CSV")
    parser.add_argument("input_csv", type=Path, help="шлях до вхідного CSV")
    parser.add_argument("output_report", type=Path, help="шлях до вихідного TXT-звіту")
    parser.add_argument("--round", dest="round_number", type=int, default=3, help="номер туру (типово: 3)")
    args = parser.parse_args()
    try:
        records = load_records(args.input_csv)
        summary = build_summary(
            records,
            "total_goals",
            "max_goal_difference",
            selected_round=args.round_number,
            total_goals="Загальна кількість голів",
            max_goal_difference="Найбільша різниця рахунку",
        )
        report_text = format_report(summary)
        write_report(args.output_report, report_text)
    except (DataError, OSError, ValueError) as error:
        sys.stderr.reconfigure(encoding="utf-8", errors="replace")
        print(f"Помилка: {error}", file=sys.stderr)
        return 1
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    print(report_text, end="")
    print(f"Звіт записано: {args.output_report}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
