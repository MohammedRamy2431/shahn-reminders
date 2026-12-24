package com.shahn.reminders.gateway;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import com.shahn.reminders.io.CsvFiles;

/**
 * Stands in for the billers' APIs. It reads biller_open.csv (billId,open): a bill that is not in the file is open.
 * Every call waits 200 ms, like the real APIs, so checking bills one by one is slow. Do not change this class.
 */
public class FakeBillerGateway implements BillerGateway {

    private final Map<String, Boolean> open;
    private final AtomicInteger calls = new AtomicInteger();

    public FakeBillerGateway(Path file) {
        try {
            open = CsvFiles.read(file).stream()
                    .collect(Collectors.toMap(r -> r.get(0), r -> Boolean.parseBoolean(r.get(1))));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public boolean isStillOpen(String billId) {
        calls.incrementAndGet();
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return open.getOrDefault(billId, true);
    }

    /** How many times isStillOpen was called. */
    public int calls() {
        return calls.get();
    }
}
