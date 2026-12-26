package com.shahn.reminders.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import com.shahn.reminders.domain.*;
import com.shahn.reminders.gateway.BillerGateway;
import com.shahn.reminders.notify.Notifier;
import com.shahn.reminders.repo.Repository;

/** The nightly batch. TODO Part 2: decide every bill, send the reminders and build the NightReport. */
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

    /** TODO Part 2: the text for an outcome that needs a reminder (README.md, "Messages"): a switch with patterns, and text blocks. */
    public String message(BillOutcome outcome) {
        throw new UnsupportedOperationException("TODO Part 2");
    }
}
