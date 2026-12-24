package com.shahn.reminders.domain;

/** A Shahn customer. phone is "" when the customer has no phone number on file. */
public record Customer(String customerId, String name, String phone, boolean optedOut) {

    public boolean hasPhone() {
        return !phone.isBlank();
    }
}
