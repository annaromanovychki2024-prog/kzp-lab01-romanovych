import java.util.ArrayList;
import java.util.List;

/** Документний CSV-парсер із підтримкою лапок і quoted multiline-полів. */
public final class CsvParser {
    private CsvParser() { }
    /** Розбирає весь CSV-документ на записи та поля. */
    public static List<List<String>> parseDocument(String text) throws DataStorageException {
        if (text == null) throw new DataStorageException("CSV-документ не може бути null");
        if (text.isEmpty()) return List.of();
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false, closed = false, atFieldStart = true;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (quoted) {
                if (c == '"') {
                    if (i + 1 < text.length() && text.charAt(i + 1) == '"') { field.append('"'); i++; }
                    else { quoted = false; closed = true; }
                } else field.append(c);
            } else if (closed) {
                if (c == ',') { row.add(field.toString()); field.setLength(0); closed = false; atFieldStart = true; }
                else if (c == '\r' || c == '\n') { row.add(field.toString()); rows.add(List.copyOf(row)); row = new ArrayList<>(); field.setLength(0); closed = false; atFieldStart = true; if (c == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') i++; }
                else throw new DataStorageException("Недопустимий символ після закритої CSV-лапки в позиції " + i);
            } else if (c == '"' && atFieldStart) { quoted = true; atFieldStart = false; }
            else if (c == ',') { row.add(field.toString()); field.setLength(0); atFieldStart = true; }
            else if (c == '\r' || c == '\n') { row.add(field.toString()); rows.add(List.copyOf(row)); row = new ArrayList<>(); field.setLength(0); atFieldStart = true; if (c == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') i++; }
            else { if (c == '"') throw new DataStorageException("Лапка всередині неекранованого CSV-поля"); field.append(c); atFieldStart = false; }
        }
        if (quoted) throw new DataStorageException("Незакриті лапки у CSV-документі");
        if (closed || !row.isEmpty() || field.length() > 0 || !atFieldStart) { row.add(field.toString()); rows.add(List.copyOf(row)); }
        return List.copyOf(rows);
    }
}
