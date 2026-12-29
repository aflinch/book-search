package com.example.booksearch.repository;

import com.example.booksearch.dto.BookSort;
import com.example.booksearch.dto.SortDirection;
import com.example.booksearch.model.Book;
import org.springframework.data.domain.Page;

/**
 * Custom repository fragment for native PostgreSQL full-text search.
 * Spring Data cannot derive FTS operators or dynamic ORDER BY clauses from a method name,
 * so this interface is implemented by BookSearchRepositoryCustomImpl.
 */
public interface BookSearchRepositoryCustom {
    Page<Book> searchFullText(String q, String author, Integer year,
                              BookSort sort, SortDirection dir, int page, int size);
}
