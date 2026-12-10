/** Матч регулярного чемпіонату з класичною системою 3–1–0. */
public final class LeagueMatch extends Match {
    /** Створює матч ліги. */
    public LeagueMatch(String home, String away, int homeScore, int awayScore, int attendance) {
        super(home, away, homeScore, awayScore, attendance, MatchKind.LEAGUE);
    }

    /** Перемога дає 3 очки, нічия — 1, поразка — 0. */
    @Override
    public int pointsForHomeTeam() {
        if (getHomeScore() > getAwayScore()) return 3;
        if (getHomeScore() == getAwayScore()) return 1;
        return 0;
    }

    /** Перемога дає 3 очки, нічия — 1, поразка — 0. */
    @Override
    public int pointsForAwayTeam() {
        if (getAwayScore() > getHomeScore()) return 3;
        if (getAwayScore() == getHomeScore()) return 1;
        return 0;
    }
}
