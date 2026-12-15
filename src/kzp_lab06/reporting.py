"""Формування та запис детермінованого текстового звіту."""

from pathlib import Path


def format_report(summary: dict[str, object]) -> str:
    """Перетворює підсумок на текст із фіксованим порядком рядків."""
    lines = [
        "ЗВІТ: СПОРТИВНА ЛІГА",
        f"Обраний тур: {summary['selected_round']}",
        f"Матчів у вибраному турі: {summary['selected_count']}",
        "Кількість матчів за турами:",
    ]
    round_counts = summary["round_counts"]
    for round_number, count in sorted(round_counts.items()):
        lines.append(f"  Тур {round_number}: {count}")
    teams = sorted(summary["teams"])
    lines.append(f"Унікальні команди ({len(teams)}): {', '.join(teams)}")
    for key in ("Загальна кількість голів", "Найбільша різниця рахунку"):
        if key in summary:
            lines.append(f"{key}: {summary[key]}")
    return "\n".join(lines) + "\n"


def write_report(path: Path, report_text: str) -> None:
    """Записує звіт у UTF-8, створивши батьківські каталоги за потреби."""
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline="\n") as target:
        target.write(report_text)
