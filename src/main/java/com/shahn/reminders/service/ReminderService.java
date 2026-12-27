package com.shahn.reminders.service;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import com.shahn.reminders.domain.*;
import com.shahn.reminders.gateway.BillerGateway;
import com.shahn.reminders.notify.Notifier;
import com.shahn.reminders.repo.Repository;

/** The nightly batch: decide every bill, send the reminders and build the NightReport. */
public class ReminderService {

    private final Repository<Customer, String> customers;
    private final Repository<Payment, String> payments;   // keyed by billId
    private final Clock clock;
    private final Notifier notifier;
    private final BillerGateway gateway;

    public ReminderService(Repository<Customer, String> customers, Repository<Payment, String> payments,
                           Clock clock, Notifier notifier, BillerGateway gateway) {
        this.customers = customers;
        this.payments = payments;
        this.clock = clock;
        this.notifier = notifier;
        this.gateway = gateway;
    }

    /** Tonight's date, from the clock. Never call LocalDate.now() without the clock. */
    public LocalDate runDate() {
        return LocalDate.now(clock);
    }

    public BillOutcome decide(Bill bill) {
        Biller biller = bill.biller();
        LocalDate feeDate = bill.dueDate()
                .plusDays(biller.graceDays());

        Optional<Payment> paymentOpt = payments.findById(bill.billId());

        if (paymentOpt.isPresent()){
            Payment payment = paymentOpt.get();

            if (payment.paidOn().isAfter(feeDate)){
                return new BillOutcome.PaidLate(bill, payment.paidOn(), payment.channel(), biller.lateFeePiastres());
            }
            else {
                return new BillOutcome.Paid(bill, payment.paidOn(), payment.channel());
            }
        }

        Optional<Customer> customerOpt = customers.findById(bill.customerId());

        if (customerOpt.isEmpty()){
            return new BillOutcome.Skipped(bill, "unknown customer");
        }
        Customer customer = customerOpt.get();
        if (customer.optedOut()) {
            return new BillOutcome.Skipped(bill, "opted out");
        }
        if (!customer.hasPhone()) {
            return new BillOutcome.Skipped(bill, "no phone");
        }

        LocalDate today = runDate();
        if (today.isAfter(feeDate)) {

            long daysLate = ChronoUnit.DAYS.between(
                    bill.dueDate(), today
            );

            return new BillOutcome.Overdue(bill, daysLate, biller.lateFeePiastres());
        }

        long daysLeft = ChronoUnit.DAYS.between(today, feeDate);
        if (daysLeft <= 3) {
            return new BillOutcome.DueSoon(bill, daysLeft, feeDate);
        }

        return new BillOutcome.NotDue(bill);
    }

    /** Only due-soon and overdue bills need a reminder. */
    public String message(BillOutcome outcome) {
        return switch (outcome) {
            case BillOutcome.DueSoon(var bill, var daysLeft, var feeDate) -> {
                String whenDue = "today";
                if (daysLeft == 1) {
                    whenDue = "in 1 day";
                } else if (daysLeft > 1) {
                    whenDue = "in " + daysLeft + " days";
                }
                yield """
                        Shahn: your %s bill %s of %s EGP is due %s.
                        Pay by %s to avoid a %s EGP late fee.""".formatted(
                        bill.biller().displayName(), bill.billId(), NightReport.egp(bill.amountPiastres()),
                        whenDue, feeDate, NightReport.egp(bill.biller().lateFeePiastres()));
            }
            case BillOutcome.Overdue(var bill, var daysLate, var fee) -> """
                    Shahn: your %s bill %s of %s EGP is %d days late.
                    A late fee of %s EGP applies. Pay in the Shahn app today.""".formatted(
                    bill.biller().displayName(), bill.billId(), NightReport.egp(bill.amountPiastres()),
                    daysLate, NightReport.egp(fee));
            case BillOutcome.Paid paid -> "";
            case BillOutcome.PaidLate paidLate -> "";
            case BillOutcome.Skipped skipped -> "";
            case BillOutcome.NotDue notDue -> "";
        };
    }

    /**
     * Runs the night batch: decides every bill (in bill order), sends the reminders and builds the report.
     * linesRead and rejectedLines come from the loader and go into the report as they are.
     */
    public NightReport run(List<Bill> bills, int linesRead, List<String> rejectedLines) {
        List<BillOutcome> decided = bills.stream().map(this::decide).toList();

        // Part 4: ask the billers about every DueSoon/Overdue bill in parallel; closed bills become Paid (BRANCH).
        BillerChecks.Result checks = BillerChecks.check(decided, gateway, runDate());
        List<BillOutcome> outcomes = checks.outcomes();
        Duration billerCheckTime = checks.took();

        int paid = 0, paidLate = 0, dueSoon = 0, overdue = 0, skipped = 0, notDue = 0, remindersSent = 0;
        long lateFeesPiastres = 0;
        for (BillOutcome outcome : outcomes) {
            switch (outcome) {
                case BillOutcome.Paid p -> paid++;
                case BillOutcome.PaidLate p -> {
                    paidLate++;
                    lateFeesPiastres += p.lateFeePiastres();
                }
                case BillOutcome.DueSoon d -> {
                    dueSoon++;
                    remindersSent += remind(d);
                }
                case BillOutcome.Overdue o -> {
                    overdue++;
                    lateFeesPiastres += o.lateFeePiastres();
                    remindersSent += remind(o);
                }
                case BillOutcome.Skipped s -> skipped++;
                case BillOutcome.NotDue n -> notDue++;
            }
        }
        return new NightReport(runDate(), linesRead, List.copyOf(rejectedLines),
                paid, paidLate, dueSoon, overdue, skipped, notDue,
                remindersSent, lateFeesPiastres, billerCheckTime);
    }

    /** Sends the reminder to the customer's phone; returns 1 if a message went out, 0 if not. */
    private int remind(BillOutcome outcome) {
        Optional<String> phone = customers.findById(outcome.bill().customerId())
                .filter(Customer::hasPhone)
                .map(Customer::phone);
        phone.ifPresent(p -> notifier.send(p, message(outcome)));
        return phone.isPresent() ? 1 : 0;
    }
}
