import java.util.List;

/** Самодостатні перевірки без зовнішніх бібліотек; запускати з параметром -ea. */
public final class MatchQueriesTest {
    private MatchQueriesTest() { }
    public static void main(String[] args) {
        List<Match> data = List.of(
                new LeagueMatch("A", "B", java.time.LocalDate.parse("2026-01-02"), 2, 0, 1, 100),
                new LeagueMatch("C", "D", java.time.LocalDate.parse("2026-01-01"), 1, 0, 1, 200),
                new PlayoffMatch("E", "F", java.time.LocalDate.parse("2026-01-03"), 3, 1, 2, 300),
                new LeagueMatch("A", "B", java.time.LocalDate.parse("2026-01-04"), 0, 1, 2, 400),
                new LeagueMatch("G", "H", java.time.LocalDate.parse("2026-01-05"), 1, 1, 3, 500),
                new LeagueMatch("I", "J", java.time.LocalDate.parse("2026-01-06"), 2, 1, 3, 600));
        assert MatchQueries.matchesInRound(data, 1).size() == 2;
        assert MatchQueries.scoreTexts(data).equals(List.of("2:0", "1:0", "3:1", "0:1", "1:1", "2:1"));
        assert MatchQueries.countByRound(data).get(1) == 2L;
        assert MatchQueries.homeGoalStatistics(data).getSum() == 9;
        assert MatchQueries.topByGoalDifference(data, 5).size() == 5;
        assert MatchQueries.topByGoalDifference(data, 5).get(2).getHome().equals("C");
        assert MatchQueries.topByGoalDifference(data, 5).get(3).getHome().equals("A");
        assert MatchQueries.topByGoalDifference(data, 5).get(4).getHome().equals("I");
        assert MatchQueries.findByTeams(data, "A", "B").orElseThrow().getScoreText().equals("2:0");
        assert MatchQueries.topByGoalDifference(data, 0).isEmpty();
        assert MatchQueries.topByGoalDifference(data, 99).size() == 6;
        assert MatchQueries.findByTeams(data, "B", "A").isPresent();
        assert MatchQueries.findByTeams(data, "Missing", "Pair").isEmpty();
        assert MatchQueries.matchesInRound(List.of(), 1).isEmpty();
        assert MatchQueries.homeGoalStatistics(List.of()).getCount() == 0;
        assert MatchQueries.findByTeams(List.of(), "A", "B").isEmpty();
        boolean rejected = false;
        try { MatchQueries.topByGoalDifference(data, -1); }
        catch (IllegalArgumentException ex) { rejected = true; }
        assert rejected;
        assert data.equals(List.copyOf(data));
        System.out.println("Усі тести MatchQueriesTest пройшли.");
    }
}
