package com.klinik.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface generik untuk operasi CRUD (Create, Read, Update, Delete).
 */
public interface CrudDAO<T> {
    boolean insert(T entity) throws SQLException;

    boolean update(T entity) throws SQLException;

    boolean delete(int id) throws SQLException;

    List<T> findAll() throws SQLException;

    List<T> search(String keyword) throws SQLException;
}
