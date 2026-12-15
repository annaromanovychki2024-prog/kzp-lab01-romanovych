import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/** Набір декларативних Stream API-запитів до матчів спортивної ліги. */
public final class MatchQueries {
    private MatchQueries() { }

    /** Відбирає матчі заданого туру. */
    public static List<Match> matchesInRound(List<Match> matches, int round) {
        return checked(matches).filter(m -> m.getRound() == round).toList();
    }

    /** Перетворює матчі на текстові рахунки. */
    public static List<String> scoreTexts(List<Match> matches) {
        return checked(matches).map(Match::getScoreText).toList();
    }

    /** Повертає кількість матчів за кожним туром. */
    public static Map<Integer, Long> countByRound(List<Match> matches) {
        return checked(matches).collect(Collectors.groupingBy(Match::getRound, Collectors.counting()));
    }

    /** Повертає зведену статистику голів, забитих господарями. */
    public static IntSummaryStatistics homeGoalStatistics(List<Match> matches) {
        return checked(matches).collect(Collectors.summarizingInt(Match::getHomeGoals));
    }

    /** Повертає перші N матчів за різницею рахунку спаданням і датою зростанням. */
    public static List<Match> topByGoalDifference(List<Match> matches, int n) {
        if (n < 0) throw new IllegalArgumentException("N не може бути від'ємним");
        Comparator<Match> order = Comparator.comparingInt(Match::getGoalDifference)
                .reversed().thenComparing(Match::getDate);
        return checked(matches).sorted(order).limit(n).toList();
    }

    /** Шукає перший матч між двома командами незалежно від порядку господарів і гостей. */
    public static Optional<Match> findByTeams(List<Match> matches, String teamA, String teamB) {
        Objects.requireNonNull(teamA, "Перша команда не може бути null");
        Objects.requireNonNull(teamB, "Друга команда не може бути null");
        return checked(matches).filter(m ->
                (m.getHome().equalsIgnoreCase(teamA) && m.getAway().equalsIgnoreCase(teamB))
                || (m.getHome().equalsIgnoreCase(teamB) && m.getAway().equalsIgnoreCase(teamA)))
                .findFirst();
    }

    /** Зберігає попередній показник: середня загальна кількість голів за матч. */
    public static DoubleSummaryStatistics totalGoalStatistics(List<Match> matches) {
        return checked(matches).collect(Collectors.summarizingDouble(
                m -> m.getHomeGoals() + m.getAwayGoals()));
    }

    /** Зберігає попередній показник: статистика відвідуваності. */
    public static IntSummaryStatistics attendanceStatistics(List<Match> matches) {
        return checked(matches).collect(Collectors.summarizingInt(Match::getAttendance));
    }

    private static java.util.stream.Stream<Match> checked(List<Match> matches) {
        return Objects.requireNonNull(matches, "Список матчів не може бути null").stream();
    }
}
