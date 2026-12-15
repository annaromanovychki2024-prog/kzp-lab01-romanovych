import java.time.LocalDate;

/** Матч плей-оф: нічия заборонена, переможець отримує 2 очки. */
public final class PlayoffMatch extends Match {
    public PlayoffMatch(String home, String away, LocalDate date, int homeGoals,
                        int awayGoals, int round, int attendance) {
        super(home, away, date, homeGoals, awayGoals, round, attendance);
        if (homeGoals == awayGoals) {
            throw new IllegalArgumentException("У матчі плей-оф не може бути нічиєї");
        }
    }

    @Override
    public int pointsForHomeTeam() {
        return getHomeGoals() > getAwayGoals() ? 2 : 0;
    }

    @Override
    public MatchKind getKind() { return MatchKind.PLAYOFF; }
}
