import java.time.LocalDate;

/** Спільна модель матчу спортивної ліги. */
public abstract class Match {
    private final String home;
    private final String away;
    private final LocalDate date;
    private final int homeGoals;
    private final int awayGoals;
    private final int round;
    private final int attendance;

    /** Створює матч і перевіряє коректність його полів. */
    protected Match(String home, String away, LocalDate date, int homeGoals,
                    int awayGoals, int round, int attendance) {
        if (home == null || home.isBlank() || away == null || away.isBlank()) {
            throw new IllegalArgumentException("Назви команд не можуть бути порожніми");
        }
        if (home.equalsIgnoreCase(away)) {
            throw new IllegalArgumentException("Команди матчу мають бути різними");
        }
        if (date == null || homeGoals < 0 || awayGoals < 0 || round < 1 || attendance < 0) {
            throw new IllegalArgumentException("Некоректні дані матчу");
        }
        this.home = home;
        this.away = away;
        this.date = date;
        this.homeGoals = homeGoals;
        this.awayGoals = awayGoals;
        this.round = round;
        this.attendance = attendance;
    }

    public String getHome() { return home; }
    public String getAway() { return away; }
    public LocalDate getDate() { return date; }
    public int getHomeGoals() { return homeGoals; }
    public int getAwayGoals() { return awayGoals; }
    public int getRound() { return round; }
    public int getAttendance() { return attendance; }
    public int getGoalDifference() { return Math.abs(homeGoals - awayGoals); }
    public String getScoreText() { return homeGoals + ":" + awayGoals; }

    /** Повертає очки, які отримує господар матчу за правилами підтипу. */
    public abstract int pointsForHomeTeam();

    /** Повертає тип матчу. */
    public abstract MatchKind getKind();

    @Override
    public String toString() {
        return getKind() + ";" + home + ";" + away + ";" + date + ";"
                + getScoreText() + ";" + round + ";" + attendance;
    }
}
