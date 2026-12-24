package com.shahn.reminders.notify;

/**
 * Sends one text message. Because it has one abstract method, a lambda is enough:
 * Notifier toConsole = (phone, text) -> System.out.println(phone + ": " + text);
 */
@FunctionalInterface
public interface Notifier {

    void send(String phone, String text);
}
