import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Запускає звіт спортивної ліги з потоковими запитами. */
public final class Main {
    private static final int SELECTED_ROUND = 3;
    private static final int TOP_N = 5;
    private Main() { }

    public static void main(String[] args) throws IOException {
        List<Match> matches = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        List<String> lines = Files.readAllLines(Path.of("data", "input.csv"), StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).isBlank() || lines.get(i).startsWith("#")) continue;
            try { matches.add(MatchFactory.fromCsv(lines.get(i))); }
            catch (IllegalArgumentException ex) { errors.add("Рядок " + (i + 1) + ": " + ex.getMessage()); }
        }

        // Перші чотири записи — незмінний контрольний набір попередньої роботи.
        List<Match> baseline = matches.subList(0, Math.min(4, matches.size()));
        var baselineGoalStats = MatchQueries.totalGoalStatistics(baseline);
        var baselineAttendanceStats = MatchQueries.attendanceStatistics(baseline);
        var goalStats = MatchQueries.totalGoalStatistics(matches);
        var homeStats = MatchQueries.homeGoalStatistics(matches);
        List<Match> roundMatches = MatchQueries.matchesInRound(matches, SELECTED_ROUND);
        List<String> scores = MatchQueries.scoreTexts(matches);
        Map<Integer, Long> byRound = MatchQueries.countByRound(matches);
        List<Match> top = MatchQueries.topByGoalDifference(matches, TOP_N);

        StringBuilder report = new StringBuilder();
        report.append("Спортивна ліга — Stream API\n");
        report.append("Кількість коректних матчів у розширеному наборі: ").append(matches.size()).append('\n');
        report.append("Попередні контрольні показники (перші 4 незмінні записи):\n");
        report.append(String.format(Locale.ROOT, "Середня кількість голів: %.2f%n", baselineGoalStats.getAverage()));
        report.append("Максимальна відвідуваність: ").append(baselineAttendanceStats.getMax()).append('\n');
        report.append("Загальна відвідуваність: ").append(baselineAttendanceStats.getSum()).append('\n');
        report.append(String.format(Locale.ROOT, "Середня кількість голів на розширеному наборі: %.2f%n", goalStats.getAverage()));
        report.append("Матчі туру ").append(SELECTED_ROUND).append(": ").append(roundMatches.size()).append('\n');
        report.append("Рахунки: ").append(scores).append('\n');
        report.append("Кількість матчів за турами: ").append(byRound).append('\n');
        report.append(String.format(Locale.ROOT, "Голи господарів: count=%d, min=%d, max=%d, sum=%d, avg=%.2f%n",
                homeStats.getCount(), homeStats.getMin(), homeStats.getMax(), homeStats.getSum(), homeStats.getAverage()));
        report.append("Топ-5 за різницею рахунку (дата — другий критерій):\n");
        top.forEach(m -> report.append("  ").append(m.getDate()).append(" | ")
                .append(m.getHome()).append(" — ").append(m.getAway()).append(" ")
                .append(m.getScoreText()).append(" | різниця=").append(m.getGoalDifference()).append('\n'));
        var found = MatchQueries.findByTeams(matches, "Динамо", "Шахтар");
        report.append("Пошук Динамо — Шахтар: ").append(found.map(Match::toString).orElse("Не знайдено")).append('\n');
        report.append("Пошук неіснуючої пари: ")
                .append(MatchQueries.findByTeams(matches, "Рома", "Ювентус").isPresent() ? "знайдено" : "не знайдено").append('\n');
        report.append("Очки господарів (поліморфний виклик): ")
                .append(matches.stream().mapToInt(Match::pointsForHomeTeam).sum()).append('\n');
        if (!errors.isEmpty()) report.append("Помилки:\n").append(String.join("\n", errors)).append('\n');

        System.out.print(report);
        Files.createDirectories(Path.of("out"));
        Files.writeString(Path.of("out", "report.txt"), report, StandardCharsets.UTF_8);
    }
}
