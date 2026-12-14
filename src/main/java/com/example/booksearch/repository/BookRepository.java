package com.example.booksearch.repository;

import com.example.booksearch.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {
    // TODO: Add query methods for search and insights.
    // Examples to consider:
    // - Full-text search using a native query against a tsvector column
    // - Count books by publication year
    // - Top authors by book count
}
