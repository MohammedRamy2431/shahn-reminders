package com.shahn.reminders;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;

import com.shahn.reminders.domain.Bill;
import com.shahn.reminders.domain.Biller;
import com.shahn.reminders.domain.Customer;
import com.shahn.reminders.domain.Payment;
import com.shahn.reminders.notify.Notifier;

/**
 * Shared fixtures for the team's tests.
 *
 * <p>All dates come from a fixed clock or explicit values, never from the real system clock.
 * Money is always in piastres ({@code long}).</p>
 */
public final class TestSupport {

    /** The time zone used by the production batch. */
    public static final ZoneId CAIRO = ZoneId.of("Africa/Cairo");

    /** The night every test is written for. */
    public static final LocalDate TONIGHT = LocalDate.of(2026, 12, 20);

    private TestSupport() {
    }

    /** A clock fixed at the start of 2026-12-20 in Cairo. */
    public static Clock fixedClock() {
        return fixedClock(TONIGHT);
    }

    /** A clock fixed at the start of the given date in Cairo. */
    public static Clock fixedClock(LocalDate date) {
        Objects.requireNonNull(date, "date is required");
        return Clock.fixed(date.atStartOfDay(CAIRO).toInstant(), CAIRO);
    }

    /** One SMS recorded by {@link #recordingNotifier(List)}. */
    public record SentMessage(String phone, String text) {
    }

    /**
     * A {@link Notifier} lambda that records every SMS in {@code outbox} instead of sending it.
     * Example: {@code List<SentMessage> outbox = new ArrayList<>(); Notifier n = TestSupport.recordingNotifier(outbox);}
     */
    public static Notifier recordingNotifier(List<SentMessage> outbox) {
        Objects.requireNonNull(outbox, "outbox is required");
        return (phone, text) -> outbox.add(new SentMessage(phone, text));
    }

    /** A customer with a generated name and the given phone and opt-out flag. */
    public static Customer customer(String customerId, String phone, boolean optedOut) {
        return customer(customerId, "Customer " + customerId, phone, optedOut);
    }

    public static Customer customer(String customerId, String name, String phone, boolean optedOut) {
        return new Customer(customerId, name, phone, optedOut);
    }

    /** A bill whose due date is written as yyyy-MM-dd. */
    public static Bill bill(String billId, String customerId, Biller biller,
                            long amountPiastres, String dueDate) {
        Objects.requireNonNull(dueDate, "dueDate is required");
        return bill(billId, customerId, biller, amountPiastres, LocalDate.parse(dueDate));
    }

    public static Bill bill(String billId, String customerId, Biller biller,
                            long amountPiastres, LocalDate dueDate) {
        return new Bill(billId, customerId, biller, amountPiastres, dueDate);
    }

    /** A payment whose paid-on date is written as yyyy-MM-dd. */
    public static Payment payment(String billId, String paidOn, long amountPiastres, String channel) {
        Objects.requireNonNull(paidOn, "paidOn is required");
        return payment(billId, LocalDate.parse(paidOn), amountPiastres, channel);
    }

    public static Payment payment(String billId, LocalDate paidOn, long amountPiastres, String channel) {
        return new Payment(billId, paidOn, amountPiastres, channel);
    }
}
