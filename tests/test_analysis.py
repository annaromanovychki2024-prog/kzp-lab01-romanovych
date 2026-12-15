"""Тести функцій аналізу."""

import pytest

from kzp_lab06.analysis import build_summary, count_matches_by_round, filter_by_round, unique_teams


@pytest.fixture
def records():
    return [
        {"home": "A", "away": "B", "home_score": 2, "away_score": 1, "round": 3},
        {"home": "A", "away": "C", "home_score": 0, "away_score": 0, "round": 3},
        {"home": "D", "away": "B", "home_score": 4, "away_score": 1, "round": 4},
    ]


def test_filter_by_round(records):
    assert len(filter_by_round(records, 3)) == 2
    assert filter_by_round(records, 99) == []


def test_round_counts_and_unique_teams(records):
    assert count_matches_by_round(records) == {3: 2, 4: 1}
    assert unique_teams(records) == {"A", "B", "C", "D"}


def test_summary_args_kwargs_and_default(records):
    summary = build_summary(
        records,
        "total_goals",
        "max_goal_difference",
        total_goals="Голи",
        max_goal_difference="Різниця",
    )
    assert summary["selected_round"] == 3
    assert summary["Голи"] == 3
    assert summary["Різниця"] == 1


def test_summary_empty_selected_round(records):
    summary = build_summary(records, selected_round=99)
    assert summary["selected_count"] == 0
    assert summary["total_goals"] == 0
    assert summary["max_goal_difference"] == 0


def test_unknown_metric(records):
    with pytest.raises(ValueError, match="Невідомі метрики"):
        build_summary(records, "unknown")
