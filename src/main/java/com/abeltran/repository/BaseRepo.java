package com.abeltran.repository;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

@Repository
public class BaseRepo {

    @PersistenceContext
    protected EntityManager entityManager;

    @Transactional
    public <T> T insert(T entity) {
        entityManager.persist(entity);
        return entity;
    }

    @Transactional
    public <T> T update(T entity) {
        return entityManager.merge(entity);
    }

    @Transactional
    public <T> void delete(T entity) {
        entityManager.remove(entity);
    }


}
