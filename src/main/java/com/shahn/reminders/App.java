package com.shahn.reminders;

import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Shahn's nightly reminder batch.
 * Run it from IntelliJ, or in a terminal: mvn -q compile exec:java
 * Optional arguments: the data folder (default "data") and the run date (default 2026-12-20).
 */
public class App {
    public static final ZoneId CAIRO = ZoneId.of("Africa/Cairo");

    public static void main(String[] args) throws Exception {
        Path data = Path.of(args.length > 0 ? args[0] : "data");
        LocalDate runDate = args.length > 1 ? LocalDate.parse(args[1]) : LocalDate.of(2026, 12, 20);
        Clock clock = Clock.fixed(runDate.atStartOfDay(CAIRO).toInstant(), CAIRO);
        System.out.println("Shahn night batch · data folder " + data.toAbsolutePath() + " · run date " + LocalDate.now(clock));

        // TODO Part 2: load customers.csv, bills.csv and payments.csv into repositories (reject bad bill lines with a reason),
        //              build a ReminderService with this clock, a Notifier and a FakeBillerGateway(data.resolve("biller_open.csv")),
        //              run it, and print the NightReport.
    }
}
