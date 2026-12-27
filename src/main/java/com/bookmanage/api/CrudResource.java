package com.bookmanage.api;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface CrudResource<T> {
    List<T> findAll();

    Optional<T> findById(long id);

    T create(Map<String, Object> fields);

    Optional<T> update(long id, Map<String, Object> fields);

    boolean delete(long id);

    String toJson(T entity);
}
