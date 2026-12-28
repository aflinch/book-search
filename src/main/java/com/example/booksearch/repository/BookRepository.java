package com.example.booksearch.repository;

import com.example.booksearch.dto.BookSummaryResponse;
import com.example.booksearch.dto.TopAuthorResponse;
import com.example.booksearch.dto.YearCountResponse;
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
    // Single-row aggregation for dataset totals; MIN/MAX/COUNT return null/0 when the table is empty.
    @Query("""
        SELECT new com.example.booksearch.dto.BookSummaryResponse(
            COUNT(b), MIN(b.publicationYear), MAX(b.publicationYear), COUNT(DISTINCT b.author))
        FROM Book b
        """)
    BookSummaryResponse getBookSummary();

    // Histogram of books per publication year, ignoring rows without a year.
    @Query("""
        SELECT new com.example.booksearch.dto.YearCountResponse(b.publicationYear, COUNT(b))
        FROM Book b
        WHERE b.publicationYear IS NOT NULL
        GROUP BY b.publicationYear
        ORDER BY b.publicationYear
        """)
    List<YearCountResponse> countBooksByPublicationYear();

    // Most prolific authors; blank/null authors are excluded and Pageable supplies the result limit.
    @Query("""
        SELECT new com.example.booksearch.dto.TopAuthorResponse(b.author, COUNT(b))
        FROM Book b
        WHERE b.author IS NOT NULL AND TRIM(b.author) <> ''
        GROUP BY b.author
        ORDER BY COUNT(b) DESC, b.author ASC
        """)
    List<TopAuthorResponse> findTopAuthors(Pageable pageable);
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

    // Helper for verifying the generated search_vector column is populated for every row.
    @Query(value = "SELECT count(*) FROM books WHERE search_vector IS NULL", nativeQuery = true)
    long countNullSearchVectors();

    // Legacy/simple derived query kept for reference while learning the FTS upgrade.
    List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(String title, String author);
}
