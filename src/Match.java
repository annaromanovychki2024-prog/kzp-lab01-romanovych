import java.util.Locale;
import java.util.Objects;

/**
 * Представляє один матч спортивної ліги.
 * Об'єкт зберігає незмінні дані про команди, рахунок і відвідуваність.
 */
public final class Match {
    private final String home;
    private final String away;
    private final int homeScore;
    private final int awayScore;
    private final int attendance;

    /**
     * Створює матч і перевіряє коректність усіх його полів.
     *
     * @param home назва домашньої команди
     * @param away назва гостьової команди
     * @param homeScore кількість голів домашньої команди
     * @param awayScore кількість голів гостьової команди
     * @param attendance кількість глядачів
     * @throws NullPointerException якщо назва команди null
     * @throws IllegalArgumentException якщо назва порожня або числове поле від'ємне
     */
    public Match(String home, String away, int homeScore, int awayScore, int attendance) {
        this.home = Objects.requireNonNull(home, "Назва домашньої команди не може бути null").trim();
        this.away = Objects.requireNonNull(away, "Назва гостьової команди не може бути null").trim();
        if (this.home.isBlank()) {
            throw new IllegalArgumentException("Назва домашньої команди не може бути порожньою");
        }
        if (this.away.isBlank()) {
            throw new IllegalArgumentException("Назва гостьової команди не може бути порожньою");
        }
        if (homeScore < 0 || awayScore < 0 || attendance < 0) {
            throw new IllegalArgumentException("Рахунок і відвідуваність не можуть бути від'ємними");
        }
        this.homeScore = homeScore;
        this.awayScore = awayScore;
        this.attendance = attendance;
    }

    /**
     * Створює матч із CSV-рядка формату home;away;homeScore;awayScore;attendance.
     *
     * @param line один рядок CSV
     * @return створений коректний матч
     * @throws IllegalArgumentException якщо формат або значення полів неправильні
     */
    public static Match fromCsv(String line) {
        Objects.requireNonNull(line, "CSV-рядок не може бути null");
        String[] fields = line.split(";", -1);
        if (fields.length != 5) {
            throw new IllegalArgumentException("Очікується рівно 5 полів: home;away;homeScore;awayScore;attendance");
        }
        try {
            return new Match(
                    fields[0].trim(),
                    fields[1].trim(),
                    Integer.parseInt(fields[2].trim()),
                    Integer.parseInt(fields[3].trim()),
                    Integer.parseInt(fields[4].trim()));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Числове поле має неправильний формат", exception);
        }
    }

    /** @return назва домашньої команди */
    public String getHome() { return home; }

    /** @return назва гостьової команди */
    public String getAway() { return away; }

    /** @return голи домашньої команди */
    public int getHomeScore() { return homeScore; }

    /** @return голи гостьової команди */
    public int getAwayScore() { return awayScore; }

    /** @return кількість глядачів */
    public int getAttendance() { return attendance; }

    /** Повертає зрозуміле текстове подання матчу. */
    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s — %s: %d:%d, глядачів: %d",
                home, away, homeScore, awayScore, attendance);
    }
}
