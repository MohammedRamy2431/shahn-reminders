package com.shahn.reminders.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.shahn.reminders.TestSupport;
import com.shahn.reminders.TestSupport.SentMessage;
import com.shahn.reminders.notify.Notifier;
import com.shahn.reminders.domain.Biller;
import com.shahn.reminders.domain.BillOutcome;
import com.shahn.reminders.domain.Customer;
import com.shahn.reminders.domain.Payment;
import com.shahn.reminders.repo.InMemoryRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MessageTest {
    private final LocalDate today = TestSupport.TONIGHT;
    private final List<SentMessage> sent = new ArrayList<>();
    private final Notifier notifier = TestSupport.recordingNotifier(sent);
    private final ReminderService service = new ReminderService(
            new InMemoryRepository<>(Customer::customerId), new InMemoryRepository<>(Payment::billId),
            TestSupport.fixedClock(), notifier, billId -> true);

    private String recordedMessage(BillOutcome outcome) {
        notifier.send("01000000000", service.message(outcome));
        assertEquals(1, sent.size());
        return sent.getFirst().text();
    }

    @Test
    void mostafasOverdueElectricityBill() {
        var bill = TestSupport.bill("B-1001", "C-01", Biller.ELECTRICITY, 41500, today.minusDays(5));
        assertEquals("""
                Shahn: your Electricity bill B-1001 of 415.00 EGP is 5 days late.
                A late fee of 30.00 EGP applies. Pay in the Shahn app today.""",
                recordedMessage(new BillOutcome.Overdue(bill, 5, 3000L)));
    }

    @Test
    void feeDateIsToday() {
        var bill = TestSupport.bill("B-1009", "C-06", Biller.INTERNET, 30000, today);
        assertEquals("""
                Shahn: your Internet bill B-1009 of 300.00 EGP is due today.
                Pay by 2026-12-20 to avoid a 25.00 EGP late fee.""",
                recordedMessage(new BillOutcome.DueSoon(bill, 0, today)));
    }

    @Test
    void oneDayUsesTheSingular() {
        var tomorrow = today.plusDays(1);
        var bill = TestSupport.bill("B-1002", "C-01", Biller.INTERNET, 30000, tomorrow);
        assertEquals("""
                Shahn: your Internet bill B-1002 of 300.00 EGP is due in 1 day.
                Pay by 2026-12-21 to avoid a 25.00 EGP late fee.""",
                recordedMessage(new BillOutcome.DueSoon(bill, 1, tomorrow)));
    }

    @Test
    void gracePeriodMovesTheFeeDatePastTheDueDate() {
        var bill = TestSupport.bill("B-1006", "C-03", Biller.ELECTRICITY, 52300, today.minusDays(1));
        assertEquals("""
                Shahn: your Electricity bill B-1006 of 523.00 EGP is due in 2 days.
                Pay by 2026-12-22 to avoid a 30.00 EGP late fee.""",
                recordedMessage(new BillOutcome.DueSoon(bill, 2, today.plusDays(2))));
    }

    @Test
    void outcomesWithoutRemindersHaveNoMessage() {
        var bill = TestSupport.bill("B-1003", "C-02", Biller.WATER, 8750, today.minusDays(10));
        assertEquals("", service.message(new BillOutcome.Paid(bill, today.minusDays(6), "APP")));
        assertEquals("", service.message(new BillOutcome.PaidLate(bill, today, "APP", 1500L)));
        assertEquals("", service.message(new BillOutcome.Skipped(bill, "no phone")));
        assertEquals("", service.message(new BillOutcome.NotDue(bill)));
        assertTrue(sent.isEmpty());
    }
}
