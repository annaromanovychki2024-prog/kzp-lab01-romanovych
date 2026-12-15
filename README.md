# Лабораторна робота №5 — параметризоване сховище, винятки й CSV

**Студентка:** Романович  
**Варіант:** №17 — Спортивна ліга  
**ОС:** Windows 11  
**Java:** 21

## Що реалізовано
- `Repository<T>`: `add`, незмінний знімок `all`, пошук `find(Predicate<? super T>)` без raw types.
- `DataStorageException`: checked exception із конструкторами повідомлення та `cause`.
- `@CsvColumn`: `RUNTIME` + `FIELD`.
- `MatchRecord`: плоска модель варіанта №17 з полями `homeTeam`, `awayTeam`, `date`, `homeScore`, `awayScore`, `round`; реалізовані `equals` і `hashCode`.
- `CsvExporter`: універсальний експортер на рефлексії, обходить поля класу та батьків, сортує за Java-іменем поля, екранує коми/лапки/перенесення рядка, записує UTF-8 через `Path` і `Files`.
- `CsvParser`: документний парсер, який підтримує лапки та multiline-поля.
- `Main`: зберігає поліморфні `Match` у `Repository<Match>`, виконує попередні Stream API-запити, проєктує матчі в `Repository<MatchRecord>`, експортує та перевіряє round-trip.

## CSV-контракт варіанта 17
Типи: `String, String, LocalDate, int, int, int`. Ключ відновлення: `homeTeam + awayTeam + date`.
Порядок визначається сортуванням Java-імен полів: `awayScore, awayTeam, date, homeScore, homeTeam, round`.
Фактичний заголовок: `Рахунок гостей,Гості,Дата,Рахунок господарів,Господарі,Тур`.

## Запуск у Windows 11 (CMD)
```cmd
mkdir out
javac -encoding UTF-8 -d out src\CsvColumn.java src\DataStorageException.java src\Repository.java src\Match.java src\MatchKind.java src\LeagueMatch.java src\PlayoffMatch.java src\MatchFactory.java src\MatchQueries.java src\MatchRecord.java src\CsvParser.java src\CsvExporter.java src\Main.java
java -cp out Main
javac -encoding UTF-8 -cp out -d out tests\MatchQueriesTest.java tests\Lab05Test.java
java -ea -cp out MatchQueriesTest
java -ea -cp out Lab05Test
```

Результат експорту: `target/data/matches.csv`. Текстовий звіт: `out/report.txt`.

## Перевірки
Тести перевіряють попередні Stream-запити, типобезпечність сховища, незмінність знімка, заголовок, універсальність експортера на іншому класі, кому, лапки, multiline-поле, порожній набір, некоректну кількість полів, некоректне число, пошкоджені лапки та файлову помилку з `cause`.

## Інфраструктура
Цей навчальний комплект запускається напряму через JDK 21. Maven Wrapper, JUnit 5, SpotBugs, Shade/JAR та GitHub Actions не включені й не заявляються як налаштовані. Якщо курс вимагає інженерний або повний рівень, ці компоненти потрібно додати та реально перевірити в середовищі з Maven.
