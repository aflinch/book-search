package com.example.booksearch.repository;

import com.example.booksearch.dto.BookSort;
import com.example.booksearch.dto.SortDirection;
import com.example.booksearch.model.Book;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Native FTS query implementation for the BookSearchRepositoryCustom fragment.
 * The fragment name ends in "Impl" so Spring Data JPA wires it into BookRepository.
 */
@Repository
public class BookSearchRepositoryCustomImpl implements BookSearchRepositoryCustom {

    // Explicit CASTs let PostgreSQL infer parameter types even when author/year filters are NULL.
    private static final String WHERE = """
        WHERE search_vector @@ plainto_tsquery('english', CAST(:q AS TEXT))
          AND (CAST(:author AS TEXT) IS NULL OR author ILIKE CONCAT('%', CAST(:author AS TEXT), '%'))
          AND (CAST(:year AS INTEGER) IS NULL OR publication_year = CAST(:year AS INTEGER))
        """;
    private static final String COUNT_SQL = "SELECT count(*) FROM books " + WHERE;

    private final EntityManager em;

    public BookSearchRepositoryCustomImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    public Page<Book> searchFullText(String q, String author, Integer year,
                                     BookSort sort, SortDirection dir, int page, int size) {
        // sort.orderBy(dir) comes from a fixed enum whitelist; id ASC keeps pagination deterministic.
        String sql = "SELECT * FROM books " + WHERE
                + " ORDER BY " + sort.orderBy(dir) + ", id ASC";

        // setFirstResult/setMaxResults apply LIMIT/OFFSET to the content query, not the count query.
        List<Book> content = em.createNativeQuery(sql, Book.class)
                .setParameter("q", q)
                .setParameter("author", author)
                .setParameter("year", year)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList();

        long total = ((Number) em.createNativeQuery(COUNT_SQL, Long.class)
                .setParameter("q", q)
                .setParameter("author", author)
                .setParameter("year", year)
                .getSingleResult()).longValue();

        // Wrap the page slice plus total count in Spring's Page for the stable SearchResponse DTO.
        return new PageImpl<>(content, PageRequest.of(page, size), total);
    }
}
