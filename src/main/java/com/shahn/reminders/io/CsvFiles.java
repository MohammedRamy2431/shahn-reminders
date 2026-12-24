package com.shahn.reminders.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Reads a small CSV file that has a header row. No quotes and no commas inside values. */
public final class CsvFiles {

    private CsvFiles() {
    }

    /** One data line: its line number in the file (the header is line 1) and its trimmed values. */
    public record Row(int lineNumber, List<String> values) {

        /** The value in column i, or "" when the line is shorter. */
        public String get(int i) {
            return i < values.size() ? values.get(i) : "";
        }
    }

    /** Every data line of the file, in order. Blank lines are skipped. */
    public static List<Row> read(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        List<Row> rows = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            List<String> values = Arrays.stream(line.split(",", -1)).map(String::trim).toList();
            rows.add(new Row(i + 1, values));
        }
        return rows;
    }
}
