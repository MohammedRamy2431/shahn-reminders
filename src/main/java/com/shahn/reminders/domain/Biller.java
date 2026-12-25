package com.shahn.reminders.domain;

import java.util.Locale;
import java.util.Optional;

/**
 * The billers Shahn collects for.
 */
public enum Biller {
    ELECTRICITY("Electricity", 3, 3000L),
    WATER("Water", 5, 1500L),
    GAS("Gas", 3, 2000L),
    INTERNET("Internet", 0, 2500L),
    MOBILE("Mobile", 0, 1000L);

    private final String displayName;
    private final int graceDays;
    private final long lateFeePiastres;

    Biller(String displayName, int graceDays, long lateFeePiastres) {
        this.displayName = displayName;
        this.graceDays = graceDays;
        this.lateFeePiastres = lateFeePiastres;
    }

    public String displayName() {
        return displayName;
    }

    public int graceDays() {
        return  graceDays;
    }

    public long lateFeePiastres() {
        return  lateFeePiastres;
    }

    /** " electricity " and "ELECTRICITY" give ELECTRICITY; "ELECTRICTY" gives Optional.empty(). It never throws. */
    public static Optional<Biller> fromCode(String code) {
        if(code == null || code.isBlank()) return Optional.empty();

        String value = code.trim().toUpperCase(Locale.ROOT);

        for(Biller biller : Biller.values()){
            if(biller.name().equalsIgnoreCase(value))
                return Optional.of(biller);
        }

        return Optional.empty();
    }
}
