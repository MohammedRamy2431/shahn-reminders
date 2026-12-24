package com.shahn.reminders.domain;

import java.time.LocalDate;

/**
 * How a bill ends tonight.
 * TODO Part 1: add the other five outcomes as records in this file: PaidLate, DueSoon, Overdue, Skipped and NotDue,
 * each with the data it needs (README.md, "Deciding a bill").
 * The interface is sealed, so a switch over BillOutcome needs no default branch, and the compiler tells you
 * when a switch forgets an outcome.
 */
public sealed interface BillOutcome {

    Bill bill();

    record Paid(Bill bill, LocalDate paidOn, String channel) implements BillOutcome {
    }
}
