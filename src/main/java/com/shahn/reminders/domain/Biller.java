package com.shahn.reminders.domain;

import java.util.Optional;

/**
 * The billers Shahn collects for.
 * TODO Part 1: give every constant its display name, grace days and late fee (README.md, "Billers"),
 * keep them in final fields set by a constructor, and implement the methods below.
 */
public enum Biller {
    ELECTRICITY, WATER, GAS, INTERNET, MOBILE;

    public String displayName() {
        throw new UnsupportedOperationException("TODO Part 1");
    }

    public int graceDays() {
        throw new UnsupportedOperationException("TODO Part 1");
    }

    public long lateFeePiastres() {
        throw new UnsupportedOperationException("TODO Part 1");
    }

    /** " electricity " and "ELECTRICITY" give ELECTRICITY; "ELECTRICTY" gives Optional.empty(). It never throws. */
    public static Optional<Biller> fromCode(String code) {
        throw new UnsupportedOperationException("TODO Part 1");
    }
}
