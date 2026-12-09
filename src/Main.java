import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Консольна програма для обробки результатів матчів спортивної ліги.
 * Читає матчі з CSV-файла, перевіряє записи та формує статистичний звіт.
 */
public class Main {

    private Main() {
        // Службовий клас не призначений для створення об'єктів.
    }

    /**
     * Точка входу в програму.
     *
     * @param args аргументи командного рядка: --input і --output
     */
    public static void main(String[] args) {
        Path input = Path.of("data", "input.csv");
        Path output = Path.of("out", "report.txt");

        for (int i = 0; i < args.length; i++) {
            if ("--help".equals(args[i])) {
                printHelp();
                return;
            } else if ("--input".equals(args[i]) && i + 1 < args.length) {
                input = Path.of(args[++i]);
            } else if ("--output".equals(args[i]) && i + 1 < args.length) {
                output = Path.of(args[++i]);
            } else {
                System.out.printf("Невідомий або неповний аргумент: %s%n", args[i]);
                printHelp();
                return;
            }
        }

        try {
            List<String> lines = Files.readAllLines(input, StandardCharsets.UTF_8);
            String report = createReport(lines);

            System.out.print(report);
            if (output.getParent() != null) {
                Files.createDirectories(output.getParent());
            }
            Files.writeString(output, report, StandardCharsets.UTF_8);
            System.out.printf("%nЗвіт збережено у файл: %s%n", output);
        } catch (IOException e) {
            System.out.printf("Помилка роботи з файлом: %s%n", e.getMessage());
        }
    }

    /** Виводить коротку довідку про запуск програми. */
    private static void printHelp() {
        System.out.println("Використання: java Main [--help] [--input файл] [--output файл]");
        System.out.println("За замовчуванням: data/input.csv та out/report.txt");
    }

    /**
     * Перевіряє записи та обчислює статистику матчів.
     *
     * @param lines рядки вхідного CSV-файла
     * @return готовий текст звіту
     */
    private static String createReport(List<String> lines) {
        int validMatches = 0;
        long totalGoals = 0;
        long totalAttendance = 0;
        int maxAttendance = 0;
        int errors = 0;

        StringBuilder errorMessages = new StringBuilder();

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();

            if (line.isEmpty()) {
                errors++;
                errorMessages.append(String.format(
                        "Рядок %d: порожній рядок%n", i + 1));
                continue;
            }

            String[] fields = line.split(";", -1);
            if (fields.length != 5) {
                errors++;
                errorMessages.append(String.format(
                        "Рядок %d: неправильна кількість полів%n", i + 1));
                continue;
            }

            String home = fields[0].trim();
            String away = fields[1].trim();

            if (home.isEmpty() || away.isEmpty()) {
                errors++;
                errorMessages.append(String.format(
                        "Рядок %d: назва команди не може бути порожньою%n", i + 1));
                continue;
            }

            try {
                int homeScore = Integer.parseInt(fields[2].trim());
                int awayScore = Integer.parseInt(fields[3].trim());
                int attendance = Integer.parseInt(fields[4].trim());

                if (homeScore < 0 || awayScore < 0 || attendance < 0) {
                    errors++;
                    errorMessages.append(String.format(
                            "Рядок %d: голи та відвідуваність не можуть бути від'ємними%n",
                            i + 1));
                    continue;
                }

                validMatches++;
                totalGoals += (long) homeScore + awayScore;
                totalAttendance += attendance;
                if (attendance > maxAttendance) {
                    maxAttendance = attendance;
                }
            } catch (NumberFormatException e) {
                errors++;
                errorMessages.append(String.format(
                        "Рядок %d: числове поле має неправильний формат%n", i + 1));
            }
        }

        double averageGoals = validMatches == 0
                ? 0.0 : (double) totalGoals / validMatches;

        StringBuilder report = new StringBuilder();
        report.append("ЗВІТ: СПОРТИВНА ЛІГА\n");
        report.append("----------------------------------------\n");
        report.append(String.format(Locale.ROOT,
                "Кількість коректних матчів: %d%n", validMatches));
        report.append(String.format(Locale.ROOT,
                "Середня кількість голів за матч: %.2f%n", averageGoals));
        report.append(String.format(Locale.ROOT,
                "Найбільша відвідуваність: %d%n", maxAttendance));
        report.append(String.format(Locale.ROOT,
                "Сумарна відвідуваність: %d%n", totalAttendance));
        report.append(String.format(Locale.ROOT,
                "Кількість помилок: %d%n", errors));

        if (errors > 0) {
            report.append("\nПОВІДОМЛЕННЯ ПРО ПОМИЛКИ:\n");
            report.append(errorMessages);
        }
        return report.toString();
    }
}
