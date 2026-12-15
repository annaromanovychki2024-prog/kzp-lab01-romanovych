import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/** Самодостатні тести сховища, анотацій, CSV, помилок і round-trip; запускати з -ea. */
public final class Lab05Test {
    private Lab05Test() { }
    private static final class OtherRecord {
        @CsvColumn("Коментар") private final String comment;
        @CsvColumn("Код") private final String code;
        OtherRecord(String code, String comment) { this.code = code; this.comment = comment; }
    }
    public static void main(String[] args) throws Exception {
        Repository<String> repository = new Repository<>();
        repository.add("one"); repository.add("two");
        assert repository.all().equals(List.of("one", "two"));
        assert repository.find(s -> s.startsWith("t")).equals(List.of("two"));
        boolean immutable = false;
        try { repository.all().add("three"); } catch (UnsupportedOperationException ex) { immutable = true; }
        assert immutable;

        Path dir = Path.of("target", "lab05-tests");
        Path csv = dir.resolve("matches.csv");
        Repository<MatchRecord> matches = new Repository<>();
        matches.add(new MatchRecord("Динамо, Київ", "Шахтар \"U\"", LocalDate.parse("2026-08-01"), 2, 1, 3));
        matches.add(new MatchRecord("Ліверпуль\nАкадемія", "Арсенал", LocalDate.parse("2026-08-02"), 3, 0, 4));
        CsvExporter.write(csv, MatchRecord.class, matches.all());
        String text = Files.readString(csv, StandardCharsets.UTF_8);
        List<List<String>> rows = CsvParser.parseDocument(text);
        assert rows.size() == 3;
        assert rows.get(0).equals(List.of("Рахунок гостей", "Гості", "Дата", "Рахунок господарів", "Господарі", "Тур"));
        Repository<MatchRecord> restored = new Repository<>();
        for (int i = 1; i < rows.size(); i++) restored.add(MatchRecord.fromFields(rows.get(i)));
        assert matches.all().equals(restored.all());
        assert text.contains("\"Динамо, Київ\"");
        assert text.contains("\"Шахтар \"\"U\"\"\"");
        assert text.contains("\"Ліверпуль\nАкадемія\"");

        Path empty = dir.resolve("empty.csv");
        CsvExporter.write(empty, MatchRecord.class, List.of());
        assert CsvParser.parseDocument(Files.readString(empty, StandardCharsets.UTF_8)).size() == 1;
        assert CsvParser.parseDocument("").isEmpty();

        Path generic = dir.resolve("other.csv");
        CsvExporter.write(generic, OtherRecord.class, List.of(new OtherRecord("X1", "Текст, з комою")));
        assert Files.readString(generic, StandardCharsets.UTF_8).contains("\"Текст, з комою\"");

        boolean badCount = false;
        try { MatchRecord.fromFields(List.of("1", "A")); } catch (DataStorageException ex) { badCount = true; }
        assert badCount;
        boolean badNumberWithCause = false;
        try { MatchRecord.fromFields(List.of("not-int", "B", "2026-01-01", "1", "A", "2")); }
        catch (DataStorageException ex) { badNumberWithCause = ex.getCause() instanceof NumberFormatException; }
        assert badNumberWithCause;
        boolean malformedCsv = false;
        try { CsvParser.parseDocument("A,\"не закрито"); } catch (DataStorageException ex) { malformedCsv = true; }
        assert malformedCsv;
        boolean fileCause = false;
        try { CsvExporter.write(dir, MatchRecord.class, matches.all()); }
        catch (DataStorageException ex) { fileCause = ex.getCause() instanceof java.io.IOException; }
        assert fileCause;
        System.out.println("Усі тести Lab05Test пройшли.");
    }
}
