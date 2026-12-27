package com.shahn.reminders;

import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import com.shahn.reminders.gateway.FakeBillerGateway;
import com.shahn.reminders.notify.ConsoleNotifier;
import com.shahn.reminders.service.DataLoader;
import com.shahn.reminders.service.NightReport;
import com.shahn.reminders.service.ReminderService;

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

        DataLoader.Batch batch = DataLoader.load(data);
        var service = new ReminderService(batch.customers(), batch.payments(), clock,
                new ConsoleNotifier(), new FakeBillerGateway(data.resolve("biller_open.csv")));
        NightReport report = service.run(batch.bills(), batch.linesRead(), batch.rejectedLines());

        report.rejectedLines().forEach(System.out::println);
        System.out.println();
        System.out.println(report.print());
    }
}
