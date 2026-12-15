"""Функції аналізу записів спортивної ліги."""

from collections.abc import Iterable

Record = dict[str, object]


def filter_by_round(records: Iterable[Record], round_number: int) -> list[Record]:
    """Повертає матчі заданого туру."""
    return [record for record in records if int(record["round"]) == round_number]


def count_matches_by_round(records: Iterable[Record]) -> dict[int, int]:
    """Підраховує кількість матчів за туром у відсортованому порядку."""
    counts: dict[int, int] = {}
    for record in records:
        round_number = int(record["round"])
        counts[round_number] = counts.get(round_number, 0) + 1
    return {number: counts[number] for number in sorted(counts)}


def unique_teams(records: Iterable[Record]) -> set[str]:
    """Повертає множину всіх команд, що зустрічаються у записах."""
    return {
        team
        for record in records
        for team in (str(record["home"]), str(record["away"]))
    }


def build_summary(
    records: list[Record],
    *metrics: str,
    selected_round: int = 3,
    **labels: str,
) -> dict[str, object]:
    """Формує підсумок для туру; демонструє *args, типовий параметр і **kwargs.

    Доступні метрики: total_goals та max_goal_difference. Якщо metrics не задано,
    обчислюються обидві метрики.
    """
    selected = filter_by_round(records, selected_round)
    available_metrics = {"total_goals", "max_goal_difference"}
    requested = metrics or ("total_goals", "max_goal_difference")
    unknown = set(requested) - available_metrics
    if unknown:
        raise ValueError(f"Невідомі метрики: {sorted(unknown)}")

    result: dict[str, object] = {
        "selected_round": selected_round,
        "selected_count": len(selected),
        "round_counts": count_matches_by_round(records),
        "teams": unique_teams(records),
    }
    for metric in requested:
        if metric == "total_goals":
            value = sum(int(item["home_score"]) + int(item["away_score"]) for item in selected)
        else:
            value = max(
                (abs(int(item["home_score"]) - int(item["away_score"])) for item in selected),
                default=0,
            )
        result[labels.get(metric, metric)] = value
    return result
