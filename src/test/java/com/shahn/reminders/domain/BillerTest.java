package com.shahn.reminders.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/** Owner: M2. Biller data and fromCode (trim, any case, Optional, never throws). */
class BillerTest {
    @ParameterizedTest
    @CsvSource({
            "ELECTRICITY, Electricity, 3, 3000",
            "WATER, Water, 5, 1500",
            "GAS, Gas, 3, 2000",
            "INTERNET, Internet, 0, 2500",
            "MOBILE, Mobile, 0, 1000"
    })
    void everyBillerHasItsDisplayNameGraceDaysAndLateFee(Biller biller, String name, int grace, long fee){
        assertEquals(name, biller.displayName());
        assertEquals(grace, biller.graceDays());
        assertEquals(fee, biller.lateFeePiastres());
    }

    @ParameterizedTest
    @CsvSource({
            "' electricity ', ELECTRICITY",
            "'  WATER',       WATER",
            "'gas  ',         GAS",
            "ELECTRICITY,     ELECTRICITY",
            "internet,        INTERNET",
            "MoBiLe,          MOBILE"
    })
    void fromCode_trimsAndIgnoresCase(String code, Biller expected){
        assertEquals(Optional.of(expected), Biller.fromCode(code));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "ELECTRICTY",
            "POWER",
            "ELEC",
            "Electricity1",
            "E LECTRICITY"
    })
    void fromCode_unknownCode_isEmpty(String code) {
        assertTrue(Biller.fromCode(code).isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    void fromCode_nullOrBlank_isEmpty(String code) {
        assertTrue(Biller.fromCode(code).isEmpty());
    }
}