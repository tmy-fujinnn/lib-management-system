package libraryConnector.db;

import java.sql.SQLException;
import java.util.List;

// CRUD Operations to be reused
public interface BookOperations<T> {

    // Adds a record then Returns empty string on success, error message on failure.
    String add(T entity);
    // Retrieve all entities.
    List<T> getAll() throws SQLException;
    // Search entities by keyword.
    List<T> search(String keyword) throws SQLException;
    // Update an existing entity. 
    String update(T entity);
    // Delete entity by its integer ID.
    String delete(int id);
}