"""Поліморфний аналіз і турнірна таблиця."""
from collections.abc import Iterable
from .models import Match, PointScorer, TournamentSummary

def filter_by_round(matches: Iterable[Match], round_number: int) -> list[Match]:
    """Відбирає матчі заданого туру."""
    return [match for match in matches if match.round_number == round_number]

def build_standings(matches: Iterable[PointScorer]) -> TournamentSummary:
    """Будує таблицю через спільний метод points(), без перевірки підтипів."""
    items = list(matches)
    stats: dict[str, dict[str, int]] = {}
    goals = 0
    for match in items:
        for team in (match.home, match.away):
            stats.setdefault(team, {"played": 0, "wins": 0, "draws": 0,
                                    "losses": 0, "gf": 0, "ga": 0, "points": 0})
        hp, ap = match.points()
        h, a = stats[match.home], stats[match.away]
        h["played"] += 1
        a["played"] += 1
        h["gf"] += match.home_score
        h["ga"] += match.away_score
        a["gf"] += match.away_score
        a["ga"] += match.home_score
        h["points"] += hp
        a["points"] += ap
        if hp > ap:
            h["wins"] += 1
            a["losses"] += 1
        elif ap > hp:
            a["wins"] += 1
            h["losses"] += 1
        else:
            h["draws"] += 1
            a["draws"] += 1
        goals += match.home_score + match.away_score
    ordered = sorted(stats.items(), key=lambda item: (
        -item[1]["points"], -(item[1]["gf"] - item[1]["ga"]),
        -item[1]["gf"], item[0].casefold()))
    table = tuple((team, s["played"], s["wins"], s["draws"], s["losses"],
                   s["gf"] - s["ga"], s["points"]) for team, s in ordered)
    return TournamentSummary(len(items), len(stats), goals, table)

def legacy_round_metrics(matches: Iterable[Match], selected_round: int = 3) -> tuple[int, int]:
    """Зберігає контрольні метрики попередньої роботи."""
    selected = filter_by_round(matches, selected_round)
    return (sum(m.home_score + m.away_score for m in selected),
            max((abs(m.home_score - m.away_score) for m in selected), default=0))
