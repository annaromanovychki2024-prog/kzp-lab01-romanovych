/** Створює об'єкти матчів із рядків CSV. */
public final class MatchFactory {
    private MatchFactory() { }

    /**
     * Розбирає старий формат із 5 полів або розширений формат із 6 полями.
     * У старому форматі типом за замовчуванням є LEAGUE.
     */
    public static Match fromCsv(String line) {
        if (line == null) throw new IllegalArgumentException("CSV-рядок не може бути null");
        String[] fields = line.split(";", -1);
        if (fields.length != 5 && fields.length != 6) {
            throw new IllegalArgumentException("Очікується 5 полів або 6-те поле LEAGUE/PLAYOFF");
        }
        try {
            String home = fields[0].trim();
            String away = fields[1].trim();
            int homeScore = Integer.parseInt(fields[2].trim());
            int awayScore = Integer.parseInt(fields[3].trim());
            int attendance = Integer.parseInt(fields[4].trim());
            MatchKind kind = fields.length == 5 ? MatchKind.LEAGUE
                    : MatchKind.valueOf(fields[5].trim().toUpperCase(java.util.Locale.ROOT));
            if (kind == MatchKind.LEAGUE) {
                return new LeagueMatch(home, away, homeScore, awayScore, attendance);
            }
            return new PlayoffMatch(home, away, homeScore, awayScore, attendance);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Некоректні дані матчу: " + exception.getMessage(), exception);
        }
    }
}
