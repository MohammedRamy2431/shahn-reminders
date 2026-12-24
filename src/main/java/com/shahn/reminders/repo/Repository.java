package com.shahn.reminders.repo;

import java.util.List;
import java.util.Optional;

/** A small generic store: T is the stored type and ID the type of its key. */
public interface Repository<T, ID> {

    void save(T item);

    Optional<T> findById(ID id);

    List<T> findAll();

    int size();
}
