package library.dao;

import library.exception.LibraryException;

import java.util.List;
import java.util.Optional;

/** Generic CRUD contract implemented by every repository. */
public interface Repository<T, ID> {
    void add(T item) throws LibraryException;
    Optional<T> findById(ID id);
    List<T> findAll();
    void update(T item) throws LibraryException;
    void delete(ID id) throws LibraryException;
}
