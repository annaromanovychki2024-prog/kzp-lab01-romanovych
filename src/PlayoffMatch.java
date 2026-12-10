/** Матч плей-оф: переможець отримує 2 очки, команда, що програла, — 0. */
public final class PlayoffMatch extends Match {
    /** Створює матч плей-оф; нічийний результат не допускається. */
    public PlayoffMatch(String home, String away, int homeScore, int awayScore, int attendance) {
        super(home, away, homeScore, awayScore, attendance, MatchKind.PLAYOFF);
        if (homeScore == awayScore) {
            throw new IllegalArgumentException("Матч плей-оф не може завершитися нічиєю");
        }
    }

    /** Переможець плей-оф отримує 2 очки. */
    @Override
    public int pointsForHomeTeam() {
        return getHomeScore() > getAwayScore() ? 2 : 0;
    }

    /** Переможець плей-оф отримує 2 очки. */
    @Override
    public int pointsForAwayTeam() {
        return getAwayScore() > getHomeScore() ? 2 : 0;
    }
}
