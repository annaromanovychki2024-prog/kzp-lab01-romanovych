/** Визначає категорію матчу спортивної ліги. */
public enum MatchKind {
    /** Матч регулярного чемпіонату. */
    LEAGUE("Матч ліги"),
    /** Матч плей-оф. */
    PLAYOFF("Матч плей-оф");

    private final String label;

    MatchKind(String label) {
        this.label = label;
    }

    /** Повертає назву категорії для звіту. */
    public String label() {
        return label;
    }
}
