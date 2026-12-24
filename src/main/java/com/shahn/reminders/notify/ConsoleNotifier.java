package com.shahn.reminders.notify;

/** Prints every message instead of sending it. Tests should use their own Notifier that records the messages. */
public class ConsoleNotifier implements Notifier {

    @Override
    public void send(String phone, String text) {
        System.out.println("SMS to " + phone + System.lineSeparator() + text + System.lineSeparator());
    }
}
