package com.ruet.covergen.repository;

import java.util.List;

/**
 * Generic repository contract for domain entities.
 *
 * @param <T> domain entity type
 */
public interface Repository<T> {
    List<T> findAll();

    void add(T item);
}
