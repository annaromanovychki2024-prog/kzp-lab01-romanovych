"""Завантаження та валідація CSV-файлів спортивної ліги."""

import csv
from pathlib import Path

from .errors import DataError

REQUIRED_FIELDS = {"home", "away", "date", "home_score", "away_score", "round"}


def load_records(path: Path) -> list[dict[str, object]]:
    """Зчитує CSV у UTF-8 та повертає записи з типізованими полями.

    Порожній файл із коректним заголовком повертає порожній список.
    Помилки значень містять номер CSV-рядка та назву поля.
    """
    try:
        with path.open("r", encoding="utf-8", newline="") as source:
            reader = csv.DictReader(source)
            if reader.fieldnames is None:
                raise DataError("CSV не містить заголовка")
            if set(reader.fieldnames) != REQUIRED_FIELDS or len(reader.fieldnames) != len(REQUIRED_FIELDS):
                missing = sorted(REQUIRED_FIELDS - set(reader.fieldnames))
                extra = sorted(set(reader.fieldnames) - REQUIRED_FIELDS)
                raise DataError(f"Некоректний заголовок CSV; відсутні: {missing}, зайві: {extra}")

            records: list[dict[str, object]] = []
            for row_number, row in enumerate(reader, start=2):
                for field in REQUIRED_FIELDS:
                    if row.get(field) is None or not str(row[field]).strip():
                        raise DataError(f"Рядок {row_number}: відсутнє значення поля {field}")
                home = str(row["home"]).strip()
                away = str(row["away"]).strip()
                date = str(row["date"]).strip()
                try:
                    home_score = int(str(row["home_score"]).strip())
                except (TypeError, ValueError) as error:
                    raise DataError(f"Рядок {row_number}: поле home_score має бути цілим числом") from error
                try:
                    away_score = int(str(row["away_score"]).strip())
                except (TypeError, ValueError) as error:
                    raise DataError(f"Рядок {row_number}: поле away_score має бути цілим числом") from error
                try:
                    round_number = int(str(row["round"]).strip())
                except (TypeError, ValueError) as error:
                    raise DataError(f"Рядок {row_number}: поле round має бути цілим числом") from error
                if not home or not away:
                    raise DataError(f"Рядок {row_number}: назви команд не можуть бути порожніми")
                if home_score < 0:
                    raise DataError(f"Рядок {row_number}: home_score не може бути від'ємним")
                if away_score < 0:
                    raise DataError(f"Рядок {row_number}: away_score не може бути від'ємним")
                if round_number < 1:
                    raise DataError(f"Рядок {row_number}: round має бути додатним")
                records.append({
                    "home": home,
                    "away": away,
                    "date": date,
                    "home_score": home_score,
                    "away_score": away_score,
                    "round": round_number,
                })
            return records
    except OSError as error:
        raise DataError(f"Не вдалося прочитати CSV-файл: {path}") from error
