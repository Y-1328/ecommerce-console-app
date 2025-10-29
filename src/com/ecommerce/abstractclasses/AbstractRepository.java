package com.ecommerce.abstractclasses;

import java.util.List;

/**
 * Basic repository abstraction. Concrete repositories will implement storage-specific behaviour.
 * T - entity type, ID - id type
 */
public abstract class AbstractRepository<T, ID> {
    public abstract List<T> findAll();
    public abstract T findById(ID id);
    public abstract void save(T entity);
    public abstract void reload();
}
