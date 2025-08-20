package org.turkcell.repository;

import java.util.List;

public interface IRepository<T> {
    void save(T entity);
    void delete(Long id);
    T findById(Long id);
    List<T> findAll();
}