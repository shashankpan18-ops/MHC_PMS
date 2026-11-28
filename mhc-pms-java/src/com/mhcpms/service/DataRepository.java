package com.mhcpms.service;

import java.util.List;
import java.util.Optional;

public interface DataRepository<T> {
    List<T> findAll();

    Optional<T> findById(String id);

    void save(T entity);

    void update(T entity);

    boolean deleteById(String id);
}
