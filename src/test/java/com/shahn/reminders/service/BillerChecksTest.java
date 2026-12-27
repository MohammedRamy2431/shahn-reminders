package com.shahn.reminders.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import com.shahn.reminders.TestSupport;
import com.shahn.reminders.domain.Bill;
import com.shahn.reminders.domain.BillOutcome;
import com.shahn.reminders.domain.Biller;
import com.shahn.reminders.gateway.BillerGateway;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BillerChecksTest {

    private final LocalDate today = TestSupport.TONIGHT;

    private Bill bill(String billId) {
        return TestSupport.bill(billId, "C-01", Biller.INTERNET, 30000, today);
    }

    /** A gateway that waits 200 ms like the real one and says the given bills are closed. */
    private BillerGateway slowGateway(Set<String> closed, AtomicInteger calls) {
        return billId -> {
            calls.incrementAndGet();
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return !closed.contains(billId);
        };
    }

    @Test
    void closedBillBecomesPaidAtTheBranchAndTheOrderIsKept() {
        var dueSoon = new BillOutcome.DueSoon(bill("B-1"), 1, today.plusDays(1));
        var overdue = new BillOutcome.Overdue(bill("B-2"), 4, 2500);
        var closed = new BillOutcome.DueSoon(bill("B-3"), 0, today);

        var result = BillerChecks.check(List.of(dueSoon, overdue, closed),
                slowGateway(Set.of("B-3"), new AtomicInteger()), today);

        assertEquals(List.of(dueSoon, overdue, new BillOutcome.Paid(bill("B-3"), today, "BRANCH")),
                result.outcomes());
    }

    @Test
    void onlyDueSoonAndOverdueBillsAreChecked() {
        var calls = new AtomicInteger();
        List<BillOutcome> noReminder = List.of(
                new BillOutcome.Paid(bill("B-1"), today, "APP"),
                new BillOutcome.PaidLate(bill("B-2"), today, "APP", 2500),
                new BillOutcome.Skipped(bill("B-3"), "opted out"),
                new BillOutcome.NotDue(bill("B-4")));

        var result = BillerChecks.check(noReminder, slowGateway(Set.of("B-1", "B-2", "B-3", "B-4"), calls), today);

        assertEquals(0, calls.get());
        assertEquals(noReminder, result.outcomes());
    }

    @Test
    void nineChecksOf200MsRunInParallel() {
        var calls = new AtomicInteger();
        List<BillOutcome> outcomes = java.util.stream.IntStream.rangeClosed(1, 9)
                .<BillOutcome>mapToObj(i -> new BillOutcome.Overdue(bill("B-" + i), i, 2500))
                .toList();

        var result = BillerChecks.check(outcomes, slowGateway(Set.of(), calls), today);

        assertEquals(9, calls.get());
        assertTrue(result.took().toMillis() < 1000,
                "sequential would take about 1800 ms, took " + result.took().toMillis() + " ms");
        assertEquals(outcomes, result.outcomes());
    }
}
