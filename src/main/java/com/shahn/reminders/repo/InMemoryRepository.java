package com.shahn.reminders.repo;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * TODO Part 1: keep the items in the order they were saved, keyed by idOf.apply(item).
 * Saving a second item with the same id replaces the first one. findAll() returns a list the caller cannot change.
 * Example: Repository<Customer, String> customers = new InMemoryRepository<>(Customer::customerId);
 */
public class InMemoryRepository<T, ID> implements Repository<T, ID> {

    private final Function<T, ID> idOf;

    public InMemoryRepository(Function<T, ID> idOf) {
        this.idOf = idOf;
    }

    @Override
    public void save(T item) {
        throw new UnsupportedOperationException("TODO Part 1");
    }

    @Override
    public Optional<T> findById(ID id) {
        throw new UnsupportedOperationException("TODO Part 1");
    }

    @Override
    public List<T> findAll() {
        throw new UnsupportedOperationException("TODO Part 1");
    }

    @Override
    public int size() {
        throw new UnsupportedOperationException("TODO Part 1");
    }
}
