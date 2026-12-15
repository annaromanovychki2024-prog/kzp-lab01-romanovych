# Лабораторна робота №7 — Python OOP

**Виконавець:** Романович · **Варіант:** №17, «Спортивна ліга» · **Python:** 3.11+

## Мета
Перетворити CSV-словники Lab6 на об'єкти `Match`, два підтипи, поліморфну операцію `points()`, незмінний `TournamentSummary` і турнірну таблицю. Поля CSV збережені.

## Правило моделі
Груповий матч: перемога — 3 очки, нічия — 1 кожній команді, поразка — 0. Плей-оф: переможець отримує 3, нічия заборонена. Оскільки попередній CSV не містить поля типу матчу, у демонстраційному наборі тури 1–3 трактуються як групові, від 4 — як плей-оф.

## Запуск (Windows PowerShell)
```powershell
py -3.11 -m venv .venv
.venv\Scripts\Activate.ps1
python -m pip install -e ".[dev]"
python -m pytest
ruff check .
ruff format --check .
python -m kzp_lab07.cli data/input.csv reports/summary.txt --round 3
```

## Модулі
`models.py` — класи, підтипи, Protocol, dataclass; `loader.py` — CSV → об'єкти; `analysis.py` — таблиця; `reporting.py` — звіт; `errors.py` — DataError; `cli.py` — CLI.
