# Лабораторна робота №6 — обробка даних засобами Python

**Студентка:** Романович  
**Варіант:** №17 — Спортивна ліга  
**ОС для локальної перевірки:** Windows 11  
**Python:** 3.11 або новіший

## Що робить програма

Застосунок читає `data/input.csv`, перетворює рахунок і номер туру на `int`, відбирає матчі заданого туру (типово тур 3), рахує кількість матчів за турами, формує множину команд, обчислює загальну кількість голів і найбільшу різницю рахунку у вибраному турі. Звіт записується в окремий UTF-8 TXT-файл.

## CSV варіанта №17

Заголовок: `home,away,date,home_score,away_score,round`. Типи: назви команд — `str`, дата — ISO-текст `YYYY-MM-DD`, рахунки й тур — `int`. У файлі 8 матчів, є повтори команд, текстове поле з комою (`СК, Молодість`), граничний нульовий рахунок. Вибраний тур за замовчуванням — `3`; його можна змінити параметром `--round`.

## Структура

```text
Lab06_Romanovych/
├── src/kzp_lab06/
│   ├── __init__.py
│   ├── analysis.py
│   ├── cli.py
│   ├── errors.py
│   ├── loader.py
│   └── reporting.py
├── tests/
├── data/input.csv
├── reports/
├── .github/workflows/ci.yml
├── pyproject.toml
├── README.md
└── REPORT.md
```

- `loader.py` — DictReader, UTF-8, перевірка заголовка, перетворення типів та `DataError`.
- `analysis.py` — відбір за туром, словник агрегатів, множина команд, `*args`, `**kwargs` і типовий параметр.
- `reporting.py` — стабільне форматування та запис через `with` і `Path.open`.
- `cli.py` — аргументи командного рядка та коди завершення.
- `errors.py` — власний виняток даних.

## Запуск у Windows PowerShell

```powershell
py -3.11 -m venv .venv
.venv\Scripts\Activate.ps1
python -m pip install -e ".[dev]"
python -m kzp_lab06.cli data/input.csv reports/summary.txt
```

Якщо PowerShell блокує активацію, можна виконувати команди без активації:

```powershell
.venv\Scripts\python.exe -m pip install -e ".[dev]"
.venv\Scripts\python.exe -m kzp_lab06.cli data/input.csv reports/summary.txt --round 3
```

## Перевірки та пакетування

```powershell
python -m pytest
ruff check .
ruff format --check .
python -m build
```

CLI повертає `0` за успіху та `1` для очікуваної помилки даних/файла. Для перевірки wheel у чистому середовищі:

```powershell
python -m venv .venv-wheel
.venv-wheel\Scripts\python -m pip install --no-deps dist\kzp_lab06_romanovych-0.1.0-py3-none-any.whl
.venv-wheel\Scripts\python -m kzp_lab06.cli data/input.csv reports/wheel-summary.txt
```

На macOS/Linux інтерпретатор чистого середовища розташований у `.venv-wheel/bin/python`.

## CI

Workflow `.github/workflows/ci.yml` запускає pytest, Ruff і збірку wheel на Ubuntu, Windows та macOS; wheel завантажується як артефакт. Фактичний статус CI з'явиться після push у GitHub.
