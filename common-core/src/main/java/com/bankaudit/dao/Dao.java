package com.bankaudit.dao;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

public interface Dao {

    void save(Object entity);

    void saveOrUpdate(Object entity);

    void update(Object entity);

    void delete(Object entity);

    void deleteById(Class<?> classInstance, Serializable id);

    <T> T get(Class<T> classInstance, Serializable id);

    <T> List<T> getAll(Class<T> classInstance);

    <T> T getUniqueEntityByMatchingProperties(Class<T> classInstance, Map<String, Object> properties);

    <T> List<T> getEntitiesByMatchingProperties(Class<T> classInstance, Map<String, Object> properties);

    void flushSession();
}
