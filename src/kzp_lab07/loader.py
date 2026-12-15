"""Завантаження CSV і створення об'єктів."""
import csv
from pathlib import Path
from .errors import DataError
from .models import GroupMatch, Match, PlayoffMatch

REQUIRED_FIELDS = {"home", "away", "date", "home_score", "away_score", "round"}

def build_match(row: dict[str, str], row_number: int) -> Match:
    """Перетворює CSV-рядок на відповідний підтип матчу."""
    for field in REQUIRED_FIELDS:
        if row.get(field) is None or not str(row[field]).strip():
            raise DataError(f"Рядок {row_number}: відсутнє значення поля {field}")
    try:
        home_score = int(row["home_score"].strip())
        away_score = int(row["away_score"].strip())
        round_number = int(row["round"].strip())
    except ValueError as error:
        raise DataError(f"Рядок {row_number}: рахунок і round мають бути цілими числами") from error
    if home_score < 0 or away_score < 0:
        raise DataError(f"Рядок {row_number}: рахунок не може бути від'ємним")
    common = (row["home"].strip(), row["away"].strip(), row["date"].strip(),
              home_score, away_score, round_number)
    try:
        # У наборі цього варіанта тури 1–3 є груповими, від 4 — плей-оф.
        cls = GroupMatch if round_number <= 3 else PlayoffMatch
        return cls(*common)
    except ValueError as error:
        raise DataError(f"Рядок {row_number}: {error}") from error

def load_matches(path: Path) -> list[Match]:
    """Читає UTF-8 CSV, перевіряє заголовок і повертає об'єкти."""
    try:
        with path.open("r", encoding="utf-8", newline="") as source:
            reader = csv.DictReader(source)
            if reader.fieldnames is None:
                raise DataError("CSV не містить заголовка")
            if set(reader.fieldnames) != REQUIRED_FIELDS or len(reader.fieldnames) != len(REQUIRED_FIELDS):
                missing = sorted(REQUIRED_FIELDS - set(reader.fieldnames))
                extra = sorted(set(reader.fieldnames) - REQUIRED_FIELDS)
                raise DataError(f"Некоректний заголовок; відсутні: {missing}, зайві: {extra}")
            return [build_match(row, n) for n, row in enumerate(reader, start=2)]
    except OSError as error:
        raise DataError(f"Не вдалося прочитати CSV-файл: {path}") from error
