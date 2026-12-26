package com.shahn.reminders.service;

/*
 * TODO Part 3: at least 10 tests, each with a fixed Clock (Clock.fixed(...)) and a Notifier lambda that records
 * the messages in a list instead of printing them. README.md, "Tests", lists the cases every team must cover.
 */
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.shahn.reminders.domain.Bill;
import com.shahn.reminders.domain.BillOutcome;
import com.shahn.reminders.domain.Biller;
import com.shahn.reminders.domain.Customer;
import com.shahn.reminders.domain.Payment;
import com.shahn.reminders.gateway.BillerGateway;
import com.shahn.reminders.notify.Notifier;
import com.shahn.reminders.repo.InMemoryRepository;

class ReminderServiceTest {

    private static final ZoneId CAIRO = ZoneId.of("Africa/Cairo");
    private static final LocalDate TONIGHT = LocalDate.of(2026, 12, 20);

    private static final Customer MOSTAFA =
            new Customer("C-01", "Mostafa Adel", "01000000101", false);
    private static final Customer AYA =
            new Customer("C-02", "Aya Samir", "01000000102", false);
    private static final Customer KARIM =
            new Customer("C-03", "Karim Nabil", "01000000103", false);
    private static final Customer NOUR_OPTED_OUT =
            new Customer("C-04", "Nour Hassan", "01000000104", true);
    private static final Customer OMAR_NO_PHONE =
            new Customer("C-05", "Omar Fathy", "", false);
    private static final Customer SALMA =
            new Customer("C-06", "Salma Youssef", "01000000106", false);


    @Test
    void shouldReturnPaidWhenPaymentIsOnTheFeeDate() {
        Bill bill = bill("B-1003", "C-02", Biller.ELECTRICITY,
                41_500L, "2026-12-15");
        Payment payment = payment("B-1003", "2026-12-18", 41_500L, "APP");
        ReminderService service = service(List.of(AYA), List.of(payment),
                new ArrayList<>(), openGateway());

        BillOutcome result = service.decide(bill);

        assertEquals(new BillOutcome.Paid(
                bill, LocalDate.of(2026, 12, 18), "APP"), result);
    }

    @Test
    void shouldReturnPaidLateWhenPaymentIsAfterTheFeeDate() {
        Bill bill = bill("B-1001", "C-01", Biller.ELECTRICITY,
                41_500L, "2026-12-15");
        Payment payment = payment("B-1001", "2026-12-19", 41_500L, "APP");
        ReminderService service = service(List.of(MOSTAFA), List.of(payment),
                new ArrayList<>(), openGateway());

        BillOutcome result = service.decide(bill);

        assertEquals(new BillOutcome.PaidLate(
                bill, LocalDate.of(2026, 12, 19), "APP", 3_000L), result);
    }

    @Test
    void shouldReturnSkippedWhenCustomerIsUnknown() {
        Bill bill = bill("B-UNKNOWN", "C-99", Biller.INTERNET,
                30_000L, "2026-12-10");
        ReminderService service = service(List.of(MOSTAFA), List.of(),
                new ArrayList<>(), openGateway());

        assertEquals(new BillOutcome.Skipped(bill, "unknown customer"),
                service.decide(bill));
    }

    @Test
    void shouldReturnSkippedWhenCustomerHasOptedOut() {
        Bill bill = bill("B-1007", "C-04", Biller.ELECTRICITY,
                33_000L, "2026-12-12");
        ReminderService service = service(List.of(NOUR_OPTED_OUT), List.of(),
                new ArrayList<>(), openGateway());

        assertEquals(new BillOutcome.Skipped(bill, "opted out"),
                service.decide(bill));
    }

    @Test
    void shouldReturnSkippedWhenCustomerHasNoPhone() {
        Bill bill = bill("B-1008", "C-05", Biller.WATER,
                6_400L, "2026-12-17");
        ReminderService service = service(List.of(OMAR_NO_PHONE), List.of(),
                new ArrayList<>(), openGateway());

        assertEquals(new BillOutcome.Skipped(bill, "no phone"),
                service.decide(bill));
    }

    @Test
    void shouldReturnOverdueWhenFeeDateHasPassed() {
        Bill bill = bill("B-OVERDUE", "C-01", Biller.ELECTRICITY,
                41_500L, "2026-12-15");
        ReminderService service = service(List.of(MOSTAFA), List.of(),
                new ArrayList<>(), openGateway());

        assertEquals(new BillOutcome.Overdue(bill, 5, 3_000L),
                service.decide(bill));
    }

    @Test
    void shouldReturnDueSoonWhenFeeDateIsWithinThreeDays() {
        Bill bill = bill("B-1006", "C-03", Biller.ELECTRICITY,
                52_300L, "2026-12-19");
        ReminderService service = service(List.of(KARIM), List.of(),
                new ArrayList<>(), openGateway());

        // Fee date is 22 December: two days from tonight.
        assertEquals(new BillOutcome.DueSoon(bill, 2, bill.dueDate().plusDays(Biller.ELECTRICITY.graceDays())),
                service.decide(bill));
    }

    @Test
    void shouldReturnNotDueWhenFeeDateIsMoreThanThreeDaysAway() {
        Bill bill = bill("B-NOT-DUE", "C-01", Biller.INTERNET,
                30_000L, "2026-12-24");
        ReminderService service = service(List.of(MOSTAFA), List.of(),
                new ArrayList<>(), openGateway());

        assertEquals(new BillOutcome.NotDue(bill), service.decide(bill));
    }

    @Test
    void shouldReturnPaidEvenWhenCustomerHasOptedOut() {
        Bill bill = bill("B-1020", "C-04", Biller.INTERNET,
                30_000L, "2026-12-19");
        Payment payment = payment("B-1020", "2026-12-19", 30_000L, "APP");
        ReminderService service = service(List.of(NOUR_OPTED_OUT), List.of(payment),
                new ArrayList<>(), openGateway());

        BillOutcome result = service.decide(bill);

        assertEquals(new BillOutcome.Paid(
                bill, LocalDate.of(2026, 12, 19), "APP"), result);
        assertFalse(result instanceof BillOutcome.Skipped);
    }

    @Test
    void shouldReturnPaidLateRatherThanSkippedForLatePaymentByOptedOutCustomer() {
        Bill bill = bill("B-OPTED-LATE", "C-04", Biller.ELECTRICITY,
                33_000L, "2026-12-12");
        Payment payment = payment("B-OPTED-LATE", "2026-12-16", 33_000L, "APP");
        ReminderService service = service(List.of(NOUR_OPTED_OUT), List.of(payment),
                new ArrayList<>(), openGateway());

        assertEquals(new BillOutcome.PaidLate(
                        bill, LocalDate.of(2026, 12, 16), "APP", 3_000L),
                service.decide(bill));
    }


    @Test
    void shouldReturnDueSoonWhenFeeDateIsExactlyToday() {
        Bill bill = bill("B-1009", "C-06", Biller.INTERNET,
                30_000L, "2026-12-20");
        ReminderService service = service(List.of(SALMA), List.of(),
                new ArrayList<>(), openGateway());

        BillOutcome result = service.decide(bill);

        assertEquals(
                new BillOutcome.DueSoon(
                        bill,
                        0,
                        bill.dueDate().plusDays(Biller.INTERNET.graceDays())
                ),
                result
        );
    }

    @Test
    void shouldReturnDueSoonWhenFeeDateIsExactlyThreeDaysAway() {
        Bill bill = bill("B-THREE-DAYS", "C-01", Biller.GAS,
                12_000L, "2026-12-20");
        ReminderService service = service(List.of(MOSTAFA), List.of(),
                new ArrayList<>(), openGateway());

        assertEquals(new BillOutcome.DueSoon(bill, 3, bill.dueDate().plusDays(Biller.GAS.graceDays())), service.decide(bill));
    }


    private static Bill bill(String billId, String customerId, Biller biller,
                             long amountPiastres, String dueDate) {
        return new Bill(billId, customerId, biller, amountPiastres,
                LocalDate.parse(dueDate));
    }

    private static Payment payment(String billId, String paidOn,
                                   long amountPiastres, String channel) {
        return new Payment(billId, LocalDate.parse(paidOn), amountPiastres, channel);
    }

    private static BillerGateway openGateway() {
        return billId -> true;
    }

    private static Clock fixedClock(LocalDate date) {
        return Clock.fixed(date.atStartOfDay(CAIRO).toInstant(), CAIRO);
    }

    private static ReminderService service(List<Customer> customers,
                                           List<Payment> payments,
                                           List<String> sentMessages,
                                           BillerGateway gateway) {
        InMemoryRepository<Customer, String> customerRepository =
                new InMemoryRepository<>(Customer::customerId);
        customers.forEach(customerRepository::save);

        InMemoryRepository<Payment, String> paymentRepository =
                new InMemoryRepository<>(Payment::billId);
        payments.forEach(paymentRepository::save);

        Notifier recordingNotifier =
                (phone, text) -> sentMessages.add(phone + "|" + text);

        return new ReminderService(customerRepository, paymentRepository,
                fixedClock(TONIGHT), recordingNotifier, gateway);
    }
}
