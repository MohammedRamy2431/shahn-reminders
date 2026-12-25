package com.shahn.reminders.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BillTest {
    @ParameterizedTest
    @CsvSource({
            "B-1001,C-01,ELECTRICITY,41500,2026-12-15",
            "B-1002,C-01,INTERNET,30000,2026-12-21",
            "B-1003, C-02, WATER, 1, 2026-12-10"
    })
    void validBill_isCreatedWithItsValues(String billId, String customerId, Biller biller, long amountPiastres, LocalDate dueDate) {
        Bill bill = new Bill(billId, customerId, biller, amountPiastres, dueDate);

        assertEquals(billId, bill.billId());
        assertEquals(customerId, bill.customerId());
        assertEquals(biller, bill.biller());
        assertEquals(amountPiastres, bill.amountPiastres());
        assertEquals(dueDate, bill.dueDate());
    }

    @ParameterizedTest
    @ValueSource(longs = {
            -5000L,
            0L
    })
    void amountZeroOrLess_isRejected(long amount){
        var e = assertThrows(IllegalArgumentException.class,
                () -> new Bill("B-1002","C-01",Biller.ELECTRICITY,amount, LocalDate.of(2026,12,24))
        );

        assertEquals("amount must be more than 0",e.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"\t", "\n", "   "})
    void missingBillId_isRejected(String billId) {
        var e = assertThrows(IllegalArgumentException.class,
                () -> new Bill(billId,"C-01",Biller.ELECTRICITY,5000L, LocalDate.of(2026,12,24))
        );

        assertEquals("billId cannot be null or blank", e.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"\t", "\n", "   "})
    void missingCustomer_isRejected(String customerId) {
        var e = assertThrows(IllegalArgumentException.class,
                () -> new Bill("B-1001", customerId, Biller.ELECTRICITY, 41500L, LocalDate.of(2026, 12, 15))
        );

        assertEquals("customerId cannot be null or blank", e.getMessage());
    }

    @Test
    void missingBiller_isRejected() {
        var e = assertThrows(IllegalArgumentException.class,
                () -> new Bill("B-1001", "C-01", null, 41500L, LocalDate.of(2026, 12, 15))
        );

        assertEquals("biller cannot be null", e.getMessage());
    }

    @Test
    void missingDueDate_isRejected() {
        var e = assertThrows(IllegalArgumentException.class,
                () -> new Bill("B-1001", "C-01", Biller.ELECTRICITY, 41500L, null)
        );

        assertEquals("dueDate cannot be null", e.getMessage());
    }
}