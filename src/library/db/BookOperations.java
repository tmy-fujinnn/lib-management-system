package library.db;

import java.sql.SQLException;
import java.util.List;

// Generic so the same CRUD contract can be reused for any entity type (not just Book),
// letting callers depend on this abstraction rather than a concrete DAO implementation.
public interface BookOperations<T> {

    // Persist a new entity. Returns empty string on success, error message on failure.
    String add(T entity);

    // Retrieve all entities.
    List<T> getAll() throws SQLException;
    
    // Search entities by keyword.
    List<T> search(String keyword) throws SQLException;

    // Update an existing entity. Returns empty string on success, error message on failure.
    String update(T entity);

    // Delete entity by its integer ID. Returns empty string on success, error message on failure.
    String delete(int id);
}