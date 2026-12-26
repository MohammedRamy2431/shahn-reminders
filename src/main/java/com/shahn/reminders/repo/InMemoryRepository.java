package com.shahn.reminders.repo;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * An in-memory repository backed by a {@link LinkedHashMap}.
 *
 * <p>Items keep the order in which their ids were first saved. Saving another item with the same id
 * replaces the old item in place. {@link #findAll()} returns an unmodifiable snapshot.</p>
 *
 * @param <T>  the stored type
 * @param <ID> the type of the key returned by {@code idOf}
 */
public class InMemoryRepository<T, ID> implements Repository<T, ID> {

    private final Function<T, ID> idOf;
    private final Map<ID, T> store = new LinkedHashMap<>();

    /**
     * @param idOf extracts the id of an item; for example {@code Customer::customerId}
     */
    public InMemoryRepository(Function<T, ID> idOf) {
        this.idOf = Objects.requireNonNull(idOf, "idOf is required");
    }

    /**
     * Saves a new item, or replaces the item already stored under the same id.
     *
     * @throws NullPointerException if the item, its id, or the id function's result is {@code null}
     */
    @Override
    public void save(T item) {
        Objects.requireNonNull(item, "item is required");
        ID id = Objects.requireNonNull(idOf.apply(item), "id is required");
        store.put(id, item);
    }

    /**
     * Finds an item by id.
     *
     * @return the item, or {@link Optional#empty()} when no item has that id
     * @throws NullPointerException if {@code id} is {@code null}
     */
    @Override
    public Optional<T> findById(ID id) {
        Objects.requireNonNull(id, "id is required");
        return Optional.ofNullable(store.get(id));
    }

    /** Returns an unmodifiable snapshot of all items in insertion order. */
    @Override
    public List<T> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public int size() {
        return store.size();
    }
}
