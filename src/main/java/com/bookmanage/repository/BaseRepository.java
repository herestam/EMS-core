package com.bookmanage.repository;

import java.util.List;
import java.util.Optional;

public interface BaseRepository<T> {
    T save(T entity);

    Optional<T> findById(long id);

    List<T> findAll();

    boolean deleteById(long id);
}