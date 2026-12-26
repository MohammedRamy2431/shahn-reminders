package com.shahn.reminders.service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DataLoaderTest {
    @Test
    void rejectsBothBrokenLinesAndKeepsReading() throws IOException {
        var batch = DataLoader.load(Path.of("data"));

        assertEquals(26, batch.linesRead());
        assertEquals(List.of(
                "bills.csv line 14: unknown biller \"ELECTRICTY\"",
                "bills.csv line 23: amount must be more than 0"), batch.rejectedLines());
        assertEquals(24, batch.bills().size());
        assertEquals("B-1024", batch.bills().getLast().billId());
    }

    @Test
    void looksUpCustomersByCustomerIdAndPaymentsByBillId() throws IOException {
        var batch = DataLoader.load(Path.of("data"));

        assertEquals(10, batch.customers().size());
        assertFalse(batch.customers().findById("C-05").orElseThrow().hasPhone());
        assertTrue(batch.customers().findById("C-04").orElseThrow().optedOut());
        assertEquals(8, batch.payments().size());
        assertEquals(8750L, batch.payments().findById("B-1003").orElseThrow().amountPiastres());
    }
}
