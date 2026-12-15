from pathlib import Path
from kzp_lab07.cli import main
from kzp_lab07.loader import load_matches
from kzp_lab07.reporting import render_report, write_report

def test_report_file(tmp_path):
    root=Path(__file__).parents[1]
    matches=load_matches(root/"data"/"input.csv")
    output=tmp_path/"nested"/"report.txt"
    write_report(matches,output)
    text=output.read_text(encoding="utf-8")
    assert "ТУРНІРНА ТАБЛИЦЯ" in text
    assert "Загальна кількість голів у вибраному турі: 8" in text
    assert render_report(matches)==text

def test_cli_success_failure(tmp_path):
    root=Path(__file__).parents[1]
    out=tmp_path/"out.txt"
    assert main([str(root/"data"/"input.csv"),str(out)])==0
    assert out.exists()
    assert main([str(tmp_path/"absent.csv"),str(out)])==1
