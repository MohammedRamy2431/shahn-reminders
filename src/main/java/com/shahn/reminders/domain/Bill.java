package com.shahn.reminders.domain;

import java.time.LocalDate;

/** One bill. Money is in piastres (100 piastres = 1 EGP): never use double for money. */
public record Bill(String billId, String customerId, Biller biller, long amountPiastres, LocalDate dueDate) {

    public Bill {
        if(billId == null || billId.isBlank()) {
            throw new IllegalArgumentException("billId cannot be null or blank");
        }

        if(customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("customerId cannot be null or blank");
        }

        if(biller == null) {
            throw new IllegalArgumentException("biller cannot be null");
        }

        if(amountPiastres <= 0) {
            throw new IllegalArgumentException("amount must be more than 0");
        }

        if(dueDate == null) {
            throw new IllegalArgumentException("dueDate cannot be null");
        }
    }
}
