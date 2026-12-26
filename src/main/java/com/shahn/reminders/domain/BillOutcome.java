package com.shahn.reminders.domain;

import java.time.LocalDate;

/**
 * How a bill ends tonight.
 * The interface is sealed, so a switch over BillOutcome needs no default branch, and the compiler tells you
 * when a switch forgets an outcome.
 *
 * <p>Money is always in piastres ({@code long}). Day counts are {@code long} because they come straight from
 * {@code ChronoUnit.DAYS.between(...)}.</p>
 */
public sealed interface BillOutcome {

    Bill bill();

    /** A payment was made on or before the fee date. */
    record Paid(Bill bill, LocalDate paidOn, String channel) implements BillOutcome { }

    /** A payment was made after the fee date; the biller's late fee applies. */
    record PaidLate(Bill bill, LocalDate paidOn, String channel, long lateFeePiastres) implements BillOutcome { }

    /**
     * No payment yet, and the fee date is tonight or at most three days away.
     *
     * @param daysLeft fee date minus tonight
     * @param feeDate  due date plus the biller's grace days
     */
    record DueSoon(Bill bill, long daysLeft, LocalDate feeDate) implements BillOutcome { }

    /**
     * No payment, and tonight is after the fee date.
     *
     * @param daysLate         tonight minus the original due date
     * @param lateFeePiastres  the biller's late fee
     */
    record Overdue(Bill bill, long daysLate, long lateFeePiastres) implements BillOutcome { }

    /** No reminder should be sent; {@code reason} says why. */
    record Skipped(Bill bill, String reason) implements BillOutcome { }

    /** Not close enough to the fee date to need a reminder yet. */
    record NotDue(Bill bill) implements BillOutcome { }
}
