package com.shahn.reminders.service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.shahn.reminders.TestSupport;
import com.shahn.reminders.TestSupport.SentMessage;
import com.shahn.reminders.gateway.FakeBillerGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The whole night batch on the real data in data/, tonight = 2026-12-20 Cairo.
 * Numbers are before Part 4 (no biller checks yet): B-1014 is still Overdue and B-1015 still DueSoon.
 * When Part 4 is merged they become Paid (BRANCH) and the numbers move to the final self-checks.
 */
class NightBatchTest {

    private final Path data = Path.of("data");
    private final List<SentMessage> sent = new ArrayList<>();
    private NightReport report;

    @BeforeEach
    void runTheBatch() throws IOException {
        DataLoader.Batch batch = DataLoader.load(data);
        var service = new ReminderService(batch.customers(), batch.payments(), TestSupport.fixedClock(),
                TestSupport.recordingNotifier(sent), new FakeBillerGateway(data.resolve("biller_open.csv")));
        report = service.run(batch.bills(), batch.linesRead(), batch.rejectedLines());
    }

    @Test
    void fullNightReportOnTheRealData() {
        assertEquals("""
                Shahn night report · 2026-12-20
                Lines read: 26 · Rejected lines: 2
                Paid 5 · Paid late 3 · Due soon 5 · Overdue 4 · Skipped 3 · Not due 4
                Reminders sent: 9 · Late fees: 150.00 EGP
                Biller checks took 0 ms""", report.print());
        assertEquals(List.of(
                "bills.csv line 14: unknown biller \"ELECTRICTY\"",
                "bills.csv line 23: amount must be more than 0"), report.rejectedLines());
    }

    @Test
    void oneReminderPerDueSoonAndOverdueBillToTheCustomersPhone() {
        assertEquals(report.dueSoon() + report.overdue(), sent.size());
        assertEquals(report.remindersSent(), sent.size());
        assertTrue(sent.contains(new SentMessage("01000000101", """
                Shahn: your Electricity bill B-1001 of 415.00 EGP is 5 days late.
                A late fee of 30.00 EGP applies. Pay in the Shahn app today.""")));
    }

    @Test
    void remindersGoOutInBillOrderAndNeverForPaidSkippedOrNotDueBills() {
        List<String> billIds = sent.stream()
                .map(m -> m.text().split(" ")[4])
                .toList();
        assertEquals(List.of("B-1001", "B-1002", "B-1006", "B-1009", "B-1011",
                "B-1014", "B-1015", "B-1017", "B-1018"), billIds);
        assertTrue(sent.stream().noneMatch(m -> m.text().contains("B-1020")), "B-1020 is Paid (payment before opt-out)");
        assertTrue(sent.stream().noneMatch(m -> m.text().contains("B-1007")), "B-1007 is Skipped (opted out)");
    }
}
