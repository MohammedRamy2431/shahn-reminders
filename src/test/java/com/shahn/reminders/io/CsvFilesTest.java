package com.shahn.reminders.io;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Given: it passes as it is, so mvn test is green before you start. */
class CsvFilesTest {

    @Test
    void skipsTheHeaderAndBlankLinesAndTrimsValues(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("sample.csv");
        Files.writeString(file, "a,b\n 1 , two \n\n3,\n");

        List<CsvFiles.Row> rows = CsvFiles.read(file);

        assertEquals(2, rows.size());
        assertEquals(List.of("1", "two"), rows.get(0).values());
        assertEquals(2, rows.get(0).lineNumber());
        assertEquals(4, rows.get(1).lineNumber());
        assertEquals("", rows.get(1).get(1));
    }
}
