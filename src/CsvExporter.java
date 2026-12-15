import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** Універсальний рефлексивний експортер об'єктів з полями, позначеними @CsvColumn. */
public final class CsvExporter {
    private CsvExporter() { }
    /** Експортує записи в UTF-8 CSV; клас потрібен також для порожнього набору. */
    public static <T> void write(Path path, Class<T> type, List<? extends T> records) throws DataStorageException {
        Objects.requireNonNull(path, "Шлях не може бути null");
        Objects.requireNonNull(type, "Клас не може бути null");
        Objects.requireNonNull(records, "Список записів не може бути null");
        List<Field> fields = annotatedFields(type);
        if (fields.isEmpty()) throw new DataStorageException("Клас " + type.getName() + " не має полів @CsvColumn");
        String header = fields.stream().map(f -> escape(f.getAnnotation(CsvColumn.class).value())).collect(Collectors.joining(","));
        StringBuilder csv = new StringBuilder(header).append('\n');
        for (T record : records) {
            if (record == null || !type.isInstance(record)) throw new DataStorageException("Список містить null або несумісний тип запису");
            List<String> values = new ArrayList<>();
            for (Field field : fields) {
                try { values.add(escape(field.get(record))); }
                catch (IllegalAccessException | RuntimeException ex) { throw new DataStorageException("Не вдалося прочитати поле " + field.getName(), ex); }
            }
            csv.append(String.join(",", values)).append('\n');
        }
        try {
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null) Files.createDirectories(parent);
            Files.writeString(path, csv.toString(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        } catch (IOException ex) { throw new DataStorageException("Не вдалося записати CSV: " + path, ex); }
    }
    /** Повертає поля класу та його батьків із детермінованим порядком. */
    static List<Field> annotatedFields(Class<?> type) throws DataStorageException {
        List<Field> fields = new ArrayList<>();
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass())
            fields.addAll(Arrays.stream(current.getDeclaredFields()).filter(f -> f.isAnnotationPresent(CsvColumn.class)).toList());
        fields.sort(Comparator.comparing(Field::getName));
        if (fields.isEmpty()) return List.of();
        for (Field field : fields) if (!field.trySetAccessible())
            throw new DataStorageException("Немає доступу до поля " + field.getName());
        return List.copyOf(fields);
    }
    /** Екранує одне значення за правилами CSV. */
    public static String escape(Object value) {
        String text = Objects.toString(value, "");
        if (text.contains(",") || text.contains("\"") || text.contains("\n") || text.contains("\r"))
            return "\"" + text.replace("\"", "\"\"") + "\"";
        return text;
    }
}
