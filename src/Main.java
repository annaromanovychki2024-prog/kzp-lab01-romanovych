import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Запускає обробку матчів спортивної ліги та формує звіт. */
public final class Main {
    private Main() { }

    /** Точка входу в програму. */
    public static void main(String[] args) {
        Path inputPath = Path.of("data", "input.csv");
        Path outputPath = Path.of("out", "report.txt");
        List<Match> matches = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        try {
            List<String> lines = Files.readAllLines(inputPath, StandardCharsets.UTF_8);
            for (int i = 0; i < lines.size(); i++) {
                try {
                    matches.add(Match.fromCsv(lines.get(i)));
                } catch (IllegalArgumentException | NullPointerException exception) {
                    errors.add("Рядок " + (i + 1) + ": " + exception.getMessage());
                }
            }
            writeReport(matches, errors, outputPath);
            printReport(matches, errors);
            System.out.println("Звіт збережено у файлі: " + outputPath);
        } catch (IOException exception) {
            System.err.println("Не вдалося прочитати або записати файл: " + exception.getMessage());
        }
    }

    private static void printReport(List<Match> matches, List<String> errors) {
        int totalGoals = 0;
        int highestAttendance = 0;
        int totalAttendance = 0;
        for (Match match : matches) {
            totalGoals += match.getHomeScore() + match.getAwayScore();
            highestAttendance = Math.max(highestAttendance, match.getAttendance());
            totalAttendance += match.getAttendance();
        }
        double averageGoals = matches.isEmpty() ? 0.0 : (double) totalGoals / matches.size();
        System.out.printf(Locale.ROOT, "Кількість коректних матчів: %d%n", matches.size());
        System.out.printf(Locale.ROOT, "Середня кількість голів: %.2f%n", averageGoals);
        System.out.printf(Locale.ROOT, "Найбільша відвідуваність: %d%n", highestAttendance);
        System.out.printf(Locale.ROOT, "Загальна відвідуваність: %d%n", totalAttendance);
        System.out.printf(Locale.ROOT, "Кількість помилок: %d%n", errors.size());
        errors.forEach(System.out::println);
    }

    private static void writeReport(List<Match> matches, List<String> errors, Path outputPath)
            throws IOException {
        int totalGoals = 0;
        int highestAttendance = 0;
        int totalAttendance = 0;
        for (Match match : matches) {
            totalGoals += match.getHomeScore() + match.getAwayScore();
            highestAttendance = Math.max(highestAttendance, match.getAttendance());
            totalAttendance += match.getAttendance();
        }
        double averageGoals = matches.isEmpty() ? 0.0 : (double) totalGoals / matches.size();
        List<String> report = new ArrayList<>();
        report.add("Кількість коректних матчів: " + matches.size());
        report.add(String.format(Locale.ROOT, "Середня кількість голів: %.2f", averageGoals));
        report.add("Найбільша відвідуваність: " + highestAttendance);
        report.add("Загальна відвідуваність: " + totalAttendance);
        report.add("Кількість помилок: " + errors.size());
        report.addAll(errors);
        Files.createDirectories(outputPath.getParent());
        Files.write(outputPath, report, StandardCharsets.UTF_8);
    }
}
