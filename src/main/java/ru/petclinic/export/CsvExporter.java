package ru.petclinic.export;

import lombok.experimental.UtilityClass;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/** CSV для Excel: UTF-8 с BOM, разделитель «;», значения с ; " и переводами строк берутся в кавычки. */
@UtilityClass
public class CsvExporter {

    /** Метка порядка байтов (BOM): по ней Excel понимает, что файл в UTF-8, и не портит кириллицу. */
    private static final String BOM = "\uFEFF";

    public byte[] write(Table table) {
        StringBuilder out = new StringBuilder(BOM);
        out.append(line(table.headers()));
        table.rows().forEach(row -> out.append(line(row)));
        return out.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String line(List<String> cells) {
        return cells.stream().map(c -> cell(c)).collect(Collectors.joining(";")) + "\r\n";
    }

    private String cell(String value) {
        boolean needsQuotes = value.contains(";") || value.contains("\"") || value.contains("\n")
                || value.contains("\r");
        return needsQuotes ? "\"" + value.replace("\"", "\"\"") + "\"" : value;
    }
}
