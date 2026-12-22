package com.example.booksearch.repository;

import com.example.booksearch.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Data access layer for Book entities.
 * Spring Data JPA provides common CRUD methods out of the box.
 */
public interface BookRepository extends JpaRepository<Book, Long> {
    // Full-text search using the precomputed search_vector (weighted in schema/load script).
    @Query(value = """
        SELECT *
        FROM books
        WHERE search_vector @@ plainto_tsquery('english', :query)
        ORDER BY ts_rank(search_vector, plainto_tsquery('english', :query)) DESC
        """, nativeQuery = true)
    List<Book> searchFullText(@Param("query") String query);

    List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(String title, String author);
}
