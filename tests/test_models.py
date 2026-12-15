from dataclasses import FrozenInstanceError
import pytest
from kzp_lab07.models import GroupMatch, PlayoffMatch, TournamentSummary

def test_group_points():
    assert GroupMatch("A","B","d",2,0,1).points() == (3,0)
    assert GroupMatch("A","B","d",0,2,1).points() == (0,3)
    assert GroupMatch("A","B","d",1,1,1).points() == (1,1)

def test_playoff_points_and_draw():
    assert PlayoffMatch("A","B","d",2,1,4).points() == (3,0)
    with pytest.raises(ValueError, match="внічию"):
        PlayoffMatch("A","B","d",1,1,4)

def test_property_boundary_and_invalid():
    m=GroupMatch("A","B","d",0,0,1)
    m.home_score=0
    assert m.home_score == 0
    with pytest.raises(ValueError): m.home_score=-1
    with pytest.raises(ValueError): m.away_score=1.5

def test_dunder_and_equality():
    a=GroupMatch("A","B","d",1,0,1)
    assert a == GroupMatch("A","B","d",1,0,1)
    assert "A — B" in str(a) and "GroupMatch" in repr(a)
    assert a != object()

def test_frozen_summary():
    summary=TournamentSummary(0,0,0,())
    with pytest.raises(FrozenInstanceError): summary.matches_count=1
