package com.shahn.reminders.repo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.shahn.reminders.TestSupport;
import com.shahn.reminders.domain.Bill;
import com.shahn.reminders.domain.Biller;

class InMemoryRepositoryTest {

    private record Item(String id, String name) {
    }

    private InMemoryRepository<Item, String> repo;

    @BeforeEach
    void setUp() {
        repo = new InMemoryRepository<>(Item::id);
    }

    @Test
    void saveAndFindById_returnsSavedItemAndUpdatesSize() {
        Item item = new Item("1", "Electricity");

        repo.save(item);

        assertEquals(1, repo.size());
        assertEquals(Optional.of(item), repo.findById("1"));
        assertEquals(List.of(item), repo.findAll());
    }

    @Test
    void findById_whenMissing_returnsEmpty() {
        assertTrue(repo.findById("unknown").isEmpty());
    }

    @Test
    void save_withSameId_replacesItemInPlaceAndKeepsOriginalOrder() {
        Item first = new Item("1", "Old");
        Item second = new Item("2", "Water");
        Item replacement = new Item("1", "New");

        repo.save(first);
        repo.save(second);
        repo.save(replacement);

        assertEquals(2, repo.size());
        assertEquals(Optional.of(replacement), repo.findById("1"));
        assertEquals(List.of(replacement, second), repo.findAll());
    }

    @Test
    void findAll_returnsAnUnmodifiableList() {
        repo.save(new Item("1", "Electricity"));

        List<Item> snapshot = repo.findAll();

        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(new Item("2", "Water")));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.remove(0));
        assertEquals(List.of(new Item("1", "Electricity")), repo.findAll());
    }

    @Test
    void findAll_isASnapshotAndDoesNotChangeWhenMoreItemsAreSaved() {
        repo.save(new Item("1", "Electricity"));
        List<Item> snapshot = repo.findAll();

        repo.save(new Item("2", "Water"));

        assertEquals(1, snapshot.size());
        assertEquals(2, repo.size());
    }

    @Test
    void save_whenItemOrIdIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> repo.save(null));
        assertThrows(NullPointerException.class, () -> repo.save(new Item(null, "No Id")));
        assertEquals(0, repo.size());
    }

    @Test
    void findById_whenIdIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> repo.findById(null));
    }

    @Test
    void constructor_whenIdFunctionIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new InMemoryRepository<Item, String>(null));
    }

    @Test
    void storesRealDomainBillsInInsertionOrderUsingTheirIdMethodReference() {
        InMemoryRepository<Bill, String> bills = new InMemoryRepository<>(Bill::billId);
        Bill electricity = TestSupport.bill(
                "B-1001", "C-01", Biller.ELECTRICITY, 41_500L, "2026-12-15");
        Bill internet = TestSupport.bill(
                "B-1002", "C-01", Biller.INTERNET, 30_000L, "2026-12-21");

        bills.save(electricity);
        bills.save(internet);

        assertEquals(2, bills.size());
        assertEquals(Optional.of(electricity), bills.findById("B-1001"));
        assertEquals(List.of(electricity, internet), bills.findAll());
    }
}
