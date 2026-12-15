"""Класи предметної області спортивної ліги."""
from dataclasses import dataclass
from typing import Protocol

class PointScorer(Protocol):
    """Спільний контракт для об'єктів, які нараховують очки."""
    home: str
    away: str
    home_score: int
    away_score: int
    def points(self) -> tuple[int, int]:
        """Повертає очки господарів і гостей."""
        ...

class Match:
    """Базовий матч із перевіркою рахунку."""
    def __init__(self, home: str, away: str, date: str, home_score: int,
                 away_score: int, round_number: int) -> None:
        if not home.strip() or not away.strip() or home == away:
            raise ValueError("Команди мають бути різними й непорожніми")
        if not date.strip() or round_number < 1:
            raise ValueError("Дата має бути задана, round має бути додатним")
        self.home, self.away, self.date = home.strip(), away.strip(), date.strip()
        self.home_score, self.away_score = home_score, away_score
        self.round_number = round_number

    @property
    def home_score(self) -> int:
        """Рахунок господарів."""
        return self._home_score

    @home_score.setter
    def home_score(self, value: int) -> None:
        if not isinstance(value, int) or isinstance(value, bool) or value < 0:
            raise ValueError("Голи господарів мають бути невід'ємним цілим числом")
        self._home_score = value

    @property
    def away_score(self) -> int:
        """Рахунок гостей."""
        return self._away_score

    @away_score.setter
    def away_score(self, value: int) -> None:
        if not isinstance(value, int) or isinstance(value, bool) or value < 0:
            raise ValueError("Голи гостей мають бути невід'ємним цілим числом")
        self._away_score = value

    def points(self) -> tuple[int, int]:
        """Операція, яку перевизначають підтипи."""
        raise NotImplementedError

    def __str__(self) -> str:
        return f"{self.home} — {self.away}: {self.home_score}:{self.away_score}"

    def __repr__(self) -> str:
        return (f"{type(self).__name__}(home={self.home!r}, away={self.away!r}, "
                f"date={self.date!r}, home_score={self.home_score!r}, "
                f"away_score={self.away_score!r}, round_number={self.round_number!r})")

    def __eq__(self, other: object) -> bool:
        if not isinstance(other, Match):
            return NotImplemented
        return type(self) is type(other) and self.__dict__ == other.__dict__

class GroupMatch(Match):
    """Групковий матч: 3 за перемогу, 1 за нічию, 0 за поразку."""
    def points(self) -> tuple[int, int]:
        if self.home_score > self.away_score:
            return 3, 0
        if self.home_score < self.away_score:
            return 0, 3
        return 1, 1

class PlayoffMatch(Match):
    """Плей-оф: 3 очки переможцю; нічия не допускається."""
    def __init__(self, home: str, away: str, date: str, home_score: int,
                 away_score: int, round_number: int) -> None:
        super().__init__(home, away, date, home_score, away_score, round_number)
        if home_score == away_score:
            raise ValueError("Матч плей-оф не може завершитися внічию")

    def points(self) -> tuple[int, int]:
        return (3, 0) if self.home_score > self.away_score else (0, 3)

@dataclass(frozen=True)
class TournamentSummary:
    """Незмінний підсумок турнірної таблиці."""
    matches_count: int
    teams_count: int
    total_goals: int
    table: tuple[tuple[str, int, int, int, int, int, int], ...]
