import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/** Запускає обробку матчів спортивної ліги та формує звіт. */
public final class Main {
    private Main() { }

    /** Точка входу в програму. */
    public static void main(String[] args) {
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        Path inputPath = Path.of("data", "input.csv");
        Path outputPath = Path.of("out", "report.txt");
        List<Match> matches = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(inputPath, StandardCharsets.UTF_8);
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).isBlank()) continue;
                try {
                    matches.add(Match.fromCsv(lines.get(i)));
                } catch (IllegalArgumentException | NullPointerException exception) {
                    errors.add("Рядок " + (i + 1) + ": " + exception.getMessage());
                }
            }
            List<String> report = buildReport(matches, errors);
            Files.createDirectories(outputPath.getParent());
            Files.write(outputPath, report, StandardCharsets.UTF_8);
            report.forEach(System.out::println);
            System.out.println("Звіт збережено у файлі: " + outputPath);
        } catch (IOException exception) {
            System.err.println("Не вдалося прочитати або записати файл: " + exception.getMessage());
        }
    }

    private static List<String> buildReport(List<Match> matches, List<String> errors) {
        int totalGoals = 0;
        int highestAttendance = 0;
        int totalAttendance = 0;
        int totalPoints = 0;
        Map<String, Integer> standings = new TreeMap<>();
        int leagueCount = 0;
        int playoffCount = 0;

        for (Match match : matches) {
            totalGoals += match.getHomeScore() + match.getAwayScore();
            highestAttendance = Math.max(highestAttendance, match.getAttendance());
            totalAttendance += match.getAttendance();
            int homePoints = match.pointsForHomeTeam();
            int awayPoints = match.pointsForAwayTeam();
            standings.merge(match.getHome(), homePoints, Integer::sum);
            standings.merge(match.getAway(), awayPoints, Integer::sum);
            totalPoints += homePoints + awayPoints;
            if (match.getKind() == MatchKind.LEAGUE) leagueCount++;
            else playoffCount++;
        }

        double averageGoals = matches.isEmpty() ? 0.0 : (double) totalGoals / matches.size();
        List<String> report = new ArrayList<>();
        report.add("Кількість коректних матчів: " + matches.size());
        report.add(String.format(Locale.ROOT, "Середня кількість голів: %.2f", averageGoals));
        report.add("Найбільша відвідуваність: " + highestAttendance);
        report.add("Загальна відвідуваність: " + totalAttendance);
        report.add("Кількість помилок: " + errors.size());
        report.add("Матчів ліги: " + leagueCount);
        report.add("Матчів плей-оф: " + playoffCount);
        report.add("Нараховано очок загалом: " + totalPoints);
        report.add("Турнірна таблиця (очки):");
        standings.forEach((team, points) -> report.add("  " + team + ": " + points));
        report.addAll(errors);
        return report;
    }
}
