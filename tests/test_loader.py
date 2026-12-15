"""Тести завантаження CSV."""

import pytest

from kzp_lab06.errors import DataError
from kzp_lab06.loader import load_records


def test_load_records_and_types(tmp_path):
    path = tmp_path / "matches.csv"
    path.write_text(
        "home,away,date,home_score,away_score,round\nA,B,2026-01-01,2,1,3\n",
        encoding="utf-8",
    )
    records = load_records(path)
    assert len(records) == 1
    assert records[0]["home_score"] == 2
    assert isinstance(records[0]["round"], int)


def test_empty_data_after_header(tmp_path):
    path = tmp_path / "empty.csv"
    path.write_text("home,away,date,home_score,away_score,round\n", encoding="utf-8")
    assert load_records(path) == []


def test_missing_column(tmp_path):
    path = tmp_path / "bad.csv"
    path.write_text("home,away,date,home_score,away_score\nA,B,2026-01-01,1,0\n", encoding="utf-8")
    with pytest.raises(DataError, match="заголовок"):
        load_records(path)


def test_bad_number_has_line_and_cause(tmp_path):
    path = tmp_path / "bad.csv"
    path.write_text(
        "home,away,date,home_score,away_score,round\nA,B,2026-01-01,no,0,3\n",
        encoding="utf-8",
    )
    with pytest.raises(DataError, match="Рядок 2") as caught:
        load_records(path)
    assert isinstance(caught.value.__cause__, ValueError)


def test_missing_value(tmp_path):
    path = tmp_path / "bad.csv"
    path.write_text(
        "home,away,date,home_score,away_score,round\nA,B,2026-01-01,1,,3\n",
        encoding="utf-8",
    )
    with pytest.raises(DataError, match="away_score"):
        load_records(path)


def test_file_error_has_cause(tmp_path):
    with pytest.raises(DataError) as caught:
        load_records(tmp_path / "missing.csv")
    assert caught.value.__cause__ is not None
