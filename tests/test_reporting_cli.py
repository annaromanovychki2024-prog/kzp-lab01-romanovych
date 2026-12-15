"""Тести звіту та CLI."""

from kzp_lab06.cli import main
from kzp_lab06.reporting import format_report, write_report


def test_write_report_utf8(tmp_path):
    output = tmp_path / "nested" / "report.txt"
    write_report(output, "Спортивна ліга\n")
    assert output.read_text(encoding="utf-8") == "Спортивна ліга\n"


def test_report_has_deterministic_teams():
    report = format_report({
        "selected_round": 3,
        "selected_count": 1,
        "round_counts": {4: 1, 3: 1},
        "teams": {"Шахтар", "Динамо"},
        "Загальна кількість голів": 3,
        "Найбільша різниця рахунку": 1,
    })
    assert report.index("Тур 3") < report.index("Тур 4")
    assert report.index("Динамо") < report.index("Шахтар")


def test_cli_success(tmp_path, monkeypatch):
    source = tmp_path / "input.csv"
    source.write_text(
        "home,away,date,home_score,away_score,round\nA,B,2026-01-01,2,1,3\n",
        encoding="utf-8",
    )
    output = tmp_path / "report.txt"
    monkeypatch.setattr("sys.argv", ["kzp-lab06", str(source), str(output)])
    assert main() == 0
    assert "Загальна кількість голів: 3" in output.read_text(encoding="utf-8")


def test_cli_failure(tmp_path, monkeypatch):
    source = tmp_path / "bad.csv"
    source.write_text("wrong,header\n", encoding="utf-8")
    output = tmp_path / "report.txt"
    monkeypatch.setattr("sys.argv", ["kzp-lab06", str(source), str(output)])
    assert main() == 1
