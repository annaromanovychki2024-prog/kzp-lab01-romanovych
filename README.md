# Лабораторна робота №4 — Stream API

**Варіант:** 17, «Спортивна ліга»  
**ОС:** Windows 11  
**Мова:** Java (потрібен JDK 17 або новіший)

## Структура
- `src/Match.java` — спільний абстрактний тип матчу.
- `src/LeagueMatch.java`, `src/PlayoffMatch.java` — підтипи з поліморфним нарахуванням очок.
- `src/MatchKind.java` — enum виду матчу.
- `src/MatchFactory.java` — створення підтипу з CSV.
- `src/MatchQueries.java` — Stream API-запити.
- `src/Main.java` — читання CSV і формування звіту.
- `data/input.csv` — контрольний набір із 8 матчів.
- `tests/MatchQueriesTest.java` — самодостатні перевірки без JUnit.

## Формат CSV
`kind;home;away;date;homeGoals;awayGoals;round;attendance`

Дата — `YYYY-MM-DD`. Вид матчу — `LEAGUE` або `PLAYOFF`. Для плей-оф нічия не допускається. Відвідуваність збережена як додаткове поле, щоб залишити попередні показники звіту.

## Компіляція і запуск у Windows CMD
З кореневої папки проєкту:

```cmd
mkdir out
javac -encoding UTF-8 -d out src\MatchKind.java src\Match.java src\LeagueMatch.java src\PlayoffMatch.java src\MatchFactory.java src\MatchQueries.java src\Main.java
java -cp out Main
```

## Запуск перевірок
```cmd
javac -encoding UTF-8 -cp out -d out tests\MatchQueriesTest.java
java -ea -cp out MatchQueriesTest
```

Після запуску звіт також записується у `out/report.txt`.

## Важливо
У цьому комплекті реалізовані всі п'ять запитів і пошук Optional, але перевірки оформлені як самодостатній Java test-runner. Maven Wrapper, JUnit 5, SpotBugs, виконуваний JAR та GitHub Actions не налаштовані. Не позначайте ці пункти як виконані, доки їх окремо не буде додано й перевірено.
