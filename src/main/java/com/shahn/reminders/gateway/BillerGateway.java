package com.shahn.reminders.gateway;

/** Asks the biller whether a bill is still open. Every call is slow: about 200 ms. */
public interface BillerGateway {

    boolean isStillOpen(String billId);
}
