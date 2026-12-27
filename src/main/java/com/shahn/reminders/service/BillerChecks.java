package com.shahn.reminders.service;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.shahn.reminders.domain.BillOutcome;
import com.shahn.reminders.gateway.BillerGateway;

/**
 * Part 4: before a reminder goes out, asks the biller whether each DueSoon / Overdue bill is still open.
 * All checks run at the same time on virtual threads. A bill that is no longer open was paid at a branch
 * today and becomes Paid with channel BRANCH. The results keep the order of the outcomes given.
 */
public final class BillerChecks {

    /** The checked outcomes (same order as the input) and how long the checks took. */
    public record Result(List<BillOutcome> outcomes, Duration took) {
    }

    private BillerChecks() {
    }

    public static Result check(List<BillOutcome> outcomes, BillerGateway gateway, LocalDate today) {
        long start = System.nanoTime();
        List<BillOutcome> checked = new ArrayList<>(outcomes.size());
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<BillOutcome>> futures = outcomes.stream()
                    .map(outcome -> executor.submit(() -> checkOne(outcome, gateway, today)))
                    .toList();
            for (Future<BillOutcome> future : futures) {
                checked.add(future.get());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("biller checks were interrupted", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("a biller check failed", e.getCause());
        }
        return new Result(List.copyOf(checked), Duration.ofNanos(System.nanoTime() - start));
    }

    /** Only bills that would get a reminder are checked; every other outcome is returned as it is. */
    private static BillOutcome checkOne(BillOutcome outcome, BillerGateway gateway, LocalDate today) {
        return switch (outcome) {
            case BillOutcome.DueSoon d -> stillOpenOrPaid(d, gateway, today);
            case BillOutcome.Overdue o -> stillOpenOrPaid(o, gateway, today);
            case BillOutcome.Paid p -> p;
            case BillOutcome.PaidLate p -> p;
            case BillOutcome.Skipped s -> s;
            case BillOutcome.NotDue n -> n;
        };
    }

    private static BillOutcome stillOpenOrPaid(BillOutcome outcome, BillerGateway gateway, LocalDate today) {
        return gateway.isStillOpen(outcome.bill().billId())
                ? outcome
                : new BillOutcome.Paid(outcome.bill(), today, "BRANCH");
    }
}
