package com.shahn.reminders.service;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

/** What the batch prints at the end. Do not change print(): the self-checks compare its output line by line. */
public record NightReport(LocalDate runDate, int linesRead, List<String> rejectedLines,
                          int paid, int paidLate, int dueSoon, int overdue, int skipped, int notDue,
                          int remindersSent, long lateFeesPiastres, Duration billerCheckTime) {

    public String print() {
        return """
                Shahn night report · %s
                Lines read: %d · Rejected lines: %d
                Paid %d · Paid late %d · Due soon %d · Overdue %d · Skipped %d · Not due %d
                Reminders sent: %d · Late fees: %s EGP
                Biller checks took %d ms""".formatted(runDate, linesRead, rejectedLines.size(),
                paid, paidLate, dueSoon, overdue, skipped, notDue, remindersSent, egp(lateFeesPiastres), billerCheckTime.toMillis());
    }

    /** 12500 piastres -> "125.00" */
    public static String egp(long piastres) {
        return "%d.%02d".formatted(piastres / 100, piastres % 100);
    }
}
