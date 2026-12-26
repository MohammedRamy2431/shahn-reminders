package com.shahn.reminders.service;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import com.shahn.reminders.domain.Bill;
import com.shahn.reminders.domain.Biller;
import com.shahn.reminders.domain.Customer;
import com.shahn.reminders.domain.Payment;
import com.shahn.reminders.io.CsvFiles;
import com.shahn.reminders.repo.InMemoryRepository;
import com.shahn.reminders.repo.Repository;

public final class DataLoader {
    private DataLoader() {
    }

    public record Batch(Repository<Customer, String> customers, Repository<Payment, String> payments,
                        List<Bill> bills, int linesRead, List<String> rejectedLines) {
    }

    public static Batch load(Path directory) throws IOException {
        var customers = new InMemoryRepository<>(Customer::customerId);
        for (var row : CsvFiles.read(directory.resolve("customers.csv"))) {
            customers.save(new Customer(row.get(0), row.get(1), row.get(2), Boolean.parseBoolean(row.get(3))));
        }

        var payments = new InMemoryRepository<>(Payment::billId);
        for (var row : CsvFiles.read(directory.resolve("payments.csv"))) {
            payments.save(new Payment(row.get(0), LocalDate.parse(row.get(1)), Long.parseLong(row.get(2)), row.get(3)));
        }

        var rows = CsvFiles.read(directory.resolve("bills.csv"));
        var bills = new InMemoryRepository<>(Bill::billId);
        var rejected = new ArrayList<String>();
        for (var row : rows) {
            try {
                bills.save(parseBill(row));
            } catch (IllegalArgumentException | DateTimeParseException error) {
                rejected.add("bills.csv line " + row.lineNumber() + ": " + error.getMessage());
            }
        }
        return new Batch(customers, payments, bills.findAll(), rows.size(), List.copyOf(rejected));
    }

    private static Bill parseBill(CsvFiles.Row row) {
        String code = row.get(2);
        Biller biller = Biller.fromCode(code)
                .orElseThrow(() -> new IllegalArgumentException("unknown biller \"" + code + "\""));
        return new Bill(row.get(0), row.get(1), biller, Long.parseLong(row.get(3)), LocalDate.parse(row.get(4)));
    }
}
