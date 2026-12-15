"""Формування та запис звіту."""
from pathlib import Path
from .analysis import build_standings, legacy_round_metrics
from .models import Match

def render_report(matches: list[Match], selected_round: int = 3) -> str:
    """Повертає детермінований текст турнірного звіту."""
    summary = build_standings(matches)
    goals, difference = legacy_round_metrics(matches, selected_round)
    lines = ["ЗВІТ: СПОРТИВНА ЛІГА", f"Матчів усього: {summary.matches_count}",
             f"Команд у таблиці: {summary.teams_count}",
             f"Загальна кількість голів: {summary.total_goals}", "",
             "ТУРНІРНА ТАБЛИЦЯ", "Команда | І | В | Н | П | РГ | О"]
    lines.extend(f"{team} | {played} | {wins} | {draws} | {losses} | {gd:+d} | {pts}"
                 for team, played, wins, draws, losses, gd, pts in summary.table)
    lines.extend(["", f"Контроль попереднього звіту (тур {selected_round}):",
                  f"Загальна кількість голів у вибраному турі: {goals}",
                  f"Найбільша різниця рахунку: {difference}"])
    return "\n".join(lines) + "\n"

def write_report(matches: list[Match], path: Path, selected_round: int = 3) -> None:
    """Записує UTF-8 звіт через контекстний менеджер."""
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline="\n") as output:
        output.write(render_report(matches, selected_round))
