import pytest
from kzp_lab07.analysis import build_standings, filter_by_round, legacy_round_metrics
from kzp_lab07.errors import DataError
from kzp_lab07.loader import load_matches
from kzp_lab07.models import GroupMatch, PlayoffMatch

def test_load_both_types_and_comma(tmp_path):
    p=tmp_path/"data.csv"
    p.write_text('home,away,date,home_score,away_score,round\n"СК, Молодість",Полісся,d,2,2,2\nA,B,d,2,1,4\n',encoding="utf-8")
    rows=load_matches(p)
    assert isinstance(rows[0],GroupMatch) and isinstance(rows[1],PlayoffMatch)
    assert rows[0].home == "СК, Молодість"

def test_empty_input(tmp_path):
    p=tmp_path/"empty.csv"
    p.write_text("home,away,date,home_score,away_score,round\n",encoding="utf-8")
    assert load_matches(p)==[] and build_standings([]).table==()

def test_invalid_csv(tmp_path):
    p=tmp_path/"bad.csv"
    p.write_text("home,away,date,home_score,away_score,round\nA,B,d,x,0,1\n",encoding="utf-8")
    with pytest.raises(DataError,match="цілими"): load_matches(p)
    p.write_text("home,away,date,home_score,round\n",encoding="utf-8")
    with pytest.raises(DataError,match="заголовок"): load_matches(p)
    p.write_text("home,away,date,home_score,away_score,round\nA,B,d,1,,1\n",encoding="utf-8")
    with pytest.raises(DataError,match="відсутнє"): load_matches(p)
    p.write_text("home,away,date,home_score,away_score,round\nA,B,d,1,1,4\n",encoding="utf-8")
    with pytest.raises(DataError,match="внічию"): load_matches(p)

def test_standings_and_legacy_metrics():
    rows=[GroupMatch("A","B","d",2,1,1),GroupMatch("B","C","d",0,0,1),
          PlayoffMatch("A","C","d",3,1,4)]
    summary=build_standings(rows)
    assert summary.matches_count==3 and summary.total_goals==7
    assert summary.table[0][0]=="A"
    assert filter_by_round(rows,1)==rows[:2]
    assert legacy_round_metrics(rows,1)==(3,1)

def test_duplicates_count_as_two_matches():
    m=GroupMatch("A","B","d",1,0,1)
    assert build_standings([m,m]).table[0][1]==2
