package com.abeltran.repository.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;


@Repository
public class BaseRepoImpl {

    @PersistenceContext
    protected EntityManager entityManager;


}
