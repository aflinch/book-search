package com.example.booksearch.repository;

import com.example.booksearch.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
    // Native SQL is used because PostgreSQL FTS operators/functions are not JPQL-native.
    @Query(
        value = """
        SELECT *
        FROM books
        WHERE search_vector @@ plainto_tsquery('english', :q)
            AND (:author IS NULL OR author ILIKE CONCAT('%', :author, '%'))
            AND (:year IS NULL OR publication_year = :year)
        ORDER BY ts_rank(search_vector, plainto_tsquery('english', :q)) DESC
        """,
        // countQuery is required for native paginated queries so Spring can compute total pages/items.
        countQuery = """
        SELECT count(*)
        FROM books
        WHERE search_vector @@ plainto_tsquery('english', :q)
            AND (:author IS NULL OR author ILIKE CONCAT('%', :author, '%'))
            AND (:year IS NULL OR publication_year = :year)
        """,
        nativeQuery = true
    )
    Page<Book> searchFullText(@Param("q") String q,
                              @Param("author") String author,
                              @Param("year") Integer year,
                              Pageable pageable);

    // Legacy/simple derived query kept for reference while learning the FTS upgrade.
    List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(String title, String author);
}
