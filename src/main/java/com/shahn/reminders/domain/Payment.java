package com.shahn.reminders.domain;

import java.time.LocalDate;

/** A payment for one bill. channel is APP or BRANCH. */
public record Payment(String billId, LocalDate paidOn, long amountPiastres, String channel) {
}
