import java.time.LocalDate;

/** Матч регулярного чемпіонату: перемога — 3 очки, нічия — 1. */
public final class LeagueMatch extends Match {
    public LeagueMatch(String home, String away, LocalDate date, int homeGoals,
                       int awayGoals, int round, int attendance) {
        super(home, away, date, homeGoals, awayGoals, round, attendance);
    }

    @Override
    public int pointsForHomeTeam() {
        if (getHomeGoals() > getAwayGoals()) return 3;
        if (getHomeGoals() == getAwayGoals()) return 1;
        return 0;
    }

    @Override
    public MatchKind getKind() { return MatchKind.LEAGUE; }
}
