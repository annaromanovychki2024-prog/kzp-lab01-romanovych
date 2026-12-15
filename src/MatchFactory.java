import java.time.LocalDate;

/** Створює поліморфні об'єкти Match з рядків CSV. */
public final class MatchFactory {
    private MatchFactory() { }

    /** Розбирає CSV-рядок формату kind;home;away;date;homeGoals;awayGoals;round;attendance. */
    public static Match fromCsv(String line) {
        if (line == null) throw new IllegalArgumentException("Рядок CSV не може бути null");
        String[] p = line.split(";", -1);
        if (p.length != 8) throw new IllegalArgumentException("Очікується 8 полів CSV");
        try {
            MatchKind kind = MatchKind.valueOf(p[0].trim().toUpperCase());
            String home = p[1].trim();
            String away = p[2].trim();
            LocalDate date = LocalDate.parse(p[3].trim());
            int hg = Integer.parseInt(p[4].trim());
            int ag = Integer.parseInt(p[5].trim());
            int round = Integer.parseInt(p[6].trim());
            int attendance = Integer.parseInt(p[7].trim());
            if (kind == MatchKind.LEAGUE) {
                return new LeagueMatch(home, away, date, hg, ag, round, attendance);
            }
            return new PlayoffMatch(home, away, date, hg, ag, round, attendance);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Некоректний запис матчу: " + ex.getMessage(), ex);
        }
    }
}
