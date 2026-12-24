package com.shahn.reminders.domain;

import java.time.LocalDate;
import java.util.Objects;

/** One bill. Money is in piastres (100 piastres = 1 EGP): never use double for money. */
public record Bill(String billId, String customerId, Biller biller, long amountPiastres, LocalDate dueDate) {

    public Bill {
        Objects.requireNonNull(billId, "billId");
        // TODO Part 1: refuse a bill that is not valid from the start (no customer, no biller, no due date,
        //              or an amount of 0 or less) with an IllegalArgumentException whose message says why.
    }
}
