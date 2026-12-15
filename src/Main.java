import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Запускає наскрізний приклад спортивної ліги: сховище, Stream API та CSV round-trip. */
public final class Main {
    private static final int SELECTED_ROUND = 3;
    private static final int TOP_N = 5;
    private Main() { }
    /** Точка входу застосунку. */
    public static void main(String[] args) throws IOException {
        Repository<Match> repository = new Repository<>();
        List<String> lines = Files.readAllLines(Path.of("data", "input.csv"), StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank() || line.startsWith("#")) continue;
            try { repository.add(MatchFactory.fromCsv(line)); }
            catch (IllegalArgumentException ex) { System.err.println("Рядок " + (i + 1) + ": " + ex.getMessage()); }
        }
        List<Match> matches = repository.all();
        List<Match> baseline = matches.subList(0, Math.min(4, matches.size()));
        var baselineGoals = MatchQueries.totalGoalStatistics(baseline);
        var baselineAttendance = MatchQueries.attendanceStatistics(baseline);
        var goalStats = MatchQueries.totalGoalStatistics(matches);
        var homeStats = MatchQueries.homeGoalStatistics(matches);
        List<Match> roundMatches = MatchQueries.matchesInRound(matches, SELECTED_ROUND);
        List<String> scores = MatchQueries.scoreTexts(matches);
        Map<Integer, Long> byRound = MatchQueries.countByRound(matches);
        List<Match> top = MatchQueries.topByGoalDifference(matches, TOP_N);

        Repository<MatchRecord> exportRepository = new Repository<>();
        matches.stream().map(MatchRecord::fromMatch).forEach(exportRepository::add);
        Path csvPath = Path.of("target", "data", "matches.csv");
        try {
            CsvExporter.write(csvPath, MatchRecord.class, exportRepository.all());
            String csvText = Files.readString(csvPath, StandardCharsets.UTF_8);
            List<List<String>> rows = CsvParser.parseDocument(csvText);
            if (rows.isEmpty()) throw new DataStorageException("CSV не містить заголовка");
            List<String> expectedHeader = CsvExporter.annotatedFields(MatchRecord.class).stream()
                    .map(f -> f.getAnnotation(CsvColumn.class).value()).toList();
            if (!rows.get(0).equals(expectedHeader)) throw new DataStorageException("Заголовок CSV не відповідає моделі");
            Repository<MatchRecord> restoredRepository = new Repository<>();
            for (int i = 1; i < rows.size(); i++) restoredRepository.add(MatchRecord.fromFields(rows.get(i)));
            boolean roundTrip = exportRepository.all().equals(restoredRepository.all());

            StringBuilder report = new StringBuilder("Спортивна ліга — Repository<T>, рефлексія та CSV\n");
            report.append("Кількість матчів: ").append(matches.size()).append('\n');
            report.append(String.format(Locale.ROOT, "Середня кількість голів у перших 4 записах: %.2f%n", baselineGoals.getAverage()));
            report.append("Максимальна відвідуваність перших 4 записів: ").append(baselineAttendance.getMax()).append('\n');
            report.append("Загальна відвідуваність перших 4 записів: ").append(baselineAttendance.getSum()).append('\n');
            report.append(String.format(Locale.ROOT, "Середня кількість голів у всіх матчах: %.2f%n", goalStats.getAverage()));
            report.append("Матчі туру ").append(SELECTED_ROUND).append(": ").append(roundMatches.size()).append('\n');
            report.append("Рахунки: ").append(scores).append('\n');
            report.append("Кількість матчів за турами: ").append(byRound).append('\n');
            report.append(String.format(Locale.ROOT, "Голи господарів: count=%d, min=%d, max=%d, sum=%d, avg=%.2f%n", homeStats.getCount(), homeStats.getMin(), homeStats.getMax(), homeStats.getSum(), homeStats.getAverage()));
            report.append("Топ-5 за різницею рахунку:\n");
            top.forEach(m -> report.append("  ").append(m.getDate()).append(" | ").append(m.getHome()).append(" — ").append(m.getAway()).append(" ").append(m.getScoreText()).append('\n'));
            report.append("Поліморфні очки господарів: ").append(matches.stream().mapToInt(Match::pointsForHomeTeam).sum()).append('\n');
            report.append("CSV: ").append(csvPath).append('\n');
            report.append("Заголовок CSV: ").append(String.join(",", rows.get(0))).append('\n');
            report.append("Round-trip (початковий список дорівнює відновленому): ").append(roundTrip).append('\n');
            if (!roundTrip) throw new DataStorageException("Round-trip перевірку не пройдено");
            System.out.print(report);
            Files.createDirectories(Path.of("out"));
            Files.writeString(Path.of("out", "report.txt"), report.toString(), StandardCharsets.UTF_8);
        } catch (DataStorageException ex) {
            throw new IllegalStateException("Помилка збереження або відновлення даних", ex);
        }
    }
}
