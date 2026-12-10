import java.util.Objects;

/**
 * Спільний абстрактний тип матчу спортивної ліги.
 * Зберігає спільні дані та визначає контракт нарахування очок командам.
 */
public abstract class Match {
    private final String home;
    private final String away;
    private final int homeScore;
    private final int awayScore;
    private final int attendance;
    private final MatchKind kind;

    /** Створює матч із перевіреними спільними даними. */
    protected Match(String home, String away, int homeScore, int awayScore,
                    int attendance, MatchKind kind) {
        this.home = requireTeamName(home, "домашньої");
        this.away = requireTeamName(away, "гостьової");
        if (homeScore < 0 || awayScore < 0 || attendance < 0) {
            throw new IllegalArgumentException("Рахунок і відвідуваність не можуть бути від'ємними");
        }
        if (this.home.equalsIgnoreCase(this.away)) {
            throw new IllegalArgumentException("Команди матчу мають бути різними");
        }
        this.homeScore = homeScore;
        this.awayScore = awayScore;
        this.attendance = attendance;
        this.kind = Objects.requireNonNull(kind, "Категорія матчу не може бути null");
    }

    private static String requireTeamName(String value, String side) {
        Objects.requireNonNull(value, "Назва " + side + " команди не може бути null");
        String result = value.trim();
        if (result.isBlank()) {
            throw new IllegalArgumentException("Назва " + side + " команди не може бути порожньою");
        }
        return result;
    }

    /** Повертає назву домашньої команди. */
    public final String getHome() { return home; }
    /** Повертає назву гостьової команди. */
    public final String getAway() { return away; }
    /** Повертає голи домашньої команди. */
    public final int getHomeScore() { return homeScore; }
    /** Повертає голи гостьової команди. */
    public final int getAwayScore() { return awayScore; }
    /** Повертає кількість глядачів. */
    public final int getAttendance() { return attendance; }
    /** Повертає категорію матчу. */
    public final MatchKind getKind() { return kind; }

    /** Створює відповідний підтип матчу з CSV-рядка. */
    public static Match fromCsv(String line) {
        return MatchFactory.fromCsv(line);
    }

    /** Обчислює очки домашньої команди за правилами конкретного підтипу. */
    public abstract int pointsForHomeTeam();

    /** Обчислює очки гостьової команди за правилами конкретного підтипу. */
    public abstract int pointsForAwayTeam();

    /** Порівнює матчі за типом і всіма спільними полями. */
    @Override
    public final boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        Match match = (Match) other;
        return homeScore == match.homeScore && awayScore == match.awayScore
                && attendance == match.attendance && home.equals(match.home)
                && away.equals(match.away) && kind == match.kind;
    }

    /** Повертає хеш-код, узгоджений з equals. */
    @Override
    public final int hashCode() {
        return Objects.hash(getClass(), home, away, homeScore, awayScore, attendance, kind);
    }

    /** Повертає текстове подання матчу. */
    @Override
    public String toString() {
        return kind.label() + ": " + home + " — " + away + " " + homeScore + ":" + awayScore;
    }
}
