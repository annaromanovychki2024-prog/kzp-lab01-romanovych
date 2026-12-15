import java.time.LocalDate;
import java.util.List;

/** Плоский запис матчу спортивної ліги для CSV-експорту (варіант 17). */
public final class MatchRecord {
    @CsvColumn("Господарі") private final String homeTeam;
    @CsvColumn("Гості") private final String awayTeam;
    @CsvColumn("Дата") private final LocalDate date;
    @CsvColumn("Рахунок господарів") private final int homeScore;
    @CsvColumn("Рахунок гостей") private final int awayScore;
    @CsvColumn("Тур") private final int round;

    /** Створює перевірений плоский запис матчу. */
    public MatchRecord(String homeTeam, String awayTeam, LocalDate date,
                       int homeScore, int awayScore, int round) {
        if (homeTeam == null || homeTeam.isBlank() || awayTeam == null || awayTeam.isBlank())
            throw new IllegalArgumentException("Назви команд не можуть бути порожніми");
        if (homeTeam.equalsIgnoreCase(awayTeam) || date == null || homeScore < 0 || awayScore < 0 || round < 1)
            throw new IllegalArgumentException("Некоректні дані матчу");
        this.homeTeam = homeTeam; this.awayTeam = awayTeam; this.date = date;
        this.homeScore = homeScore; this.awayScore = awayScore; this.round = round;
    }
    /** Відновлює запис із полів у детермінованому порядку експорту. */
    public static MatchRecord fromFields(List<String> f) throws DataStorageException {
        if (f.size() != 6) throw new DataStorageException("Очікується 6 полів MatchRecord, отримано: " + f.size());
        try {
            // Порядок: awayScore, awayTeam, date, homeScore, homeTeam, round.
            return new MatchRecord(f.get(4), f.get(1), LocalDate.parse(f.get(2)),
                    Integer.parseInt(f.get(3)), Integer.parseInt(f.get(0)), Integer.parseInt(f.get(5)));
        } catch (RuntimeException ex) {
            throw new DataStorageException("Некоректні значення полів MatchRecord", ex);
        }
    }
    /** Перетворює поліморфний матч на плоский запис для збереження. */
    public static MatchRecord fromMatch(Match match) {
        return new MatchRecord(match.getHome(), match.getAway(), match.getDate(),
                match.getHomeGoals(), match.getAwayGoals(), match.getRound());
    }
    public String getHomeTeam() { return homeTeam; }
    public String getAwayTeam() { return awayTeam; }
    public LocalDate getDate() { return date; }
    public int getHomeScore() { return homeScore; }
    public int getAwayScore() { return awayScore; }
    public int getRound() { return round; }
    @Override public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof MatchRecord that)) return false;
        return homeScore == that.homeScore && awayScore == that.awayScore && round == that.round
                && homeTeam.equals(that.homeTeam) && awayTeam.equals(that.awayTeam) && date.equals(that.date);
    }
    @Override public int hashCode() { return java.util.Objects.hash(homeTeam, awayTeam, date, homeScore, awayScore, round); }
    @Override public String toString() { return homeTeam + " — " + awayTeam + " " + homeScore + ":" + awayScore + " (" + date + ", тур " + round + ")"; }
}
