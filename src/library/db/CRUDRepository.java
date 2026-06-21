package library.db;

import java.sql.SQLException;
import java.util.List;

/**
 * Generic CRUD interface — demonstrates ABSTRACTION.
 * All DAO classes implement this contract, enforcing a consistent API.
 *
 * OOP Concept: Abstraction
 *   Hides the internal SQL details behind a clean interface.
 *   Any caller only needs to know "add / getAll / search / update / delete"
 *   without caring how each DAO implements those operations.
 */
public interface CRUDRepository<T> {

    /**
     * Persist a new entity. Returns empty string on success, error message on failure.
     */
    String add(T entity);

    /**
     * Retrieve all entities.
     */
    List<T> getAll() throws SQLException;

    /**
     * Search entities by keyword.
     */
    List<T> search(String keyword) throws SQLException;

    /**
     * Update an existing entity. Returns empty string on success, error message on failure.
     */
    String update(T entity);

    /**
     * Delete entity by its integer ID. Returns empty string on success, error message on failure.
     */
    String delete(int id);
}