package com.abeltran.service;


public interface BaseService<T> {

    public T insert(T model);

    public T update(Long id, T model);

    public void delete(Long id);

}
