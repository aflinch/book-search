package com.example.booksearch.repository;

import com.example.booksearch.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Data access layer for Book entities.
 * Spring Data JPA provides common CRUD methods out of the box.
 */
public interface BookRepository extends JpaRepository<Book, Long> {
    // Simple case-insensitive substring match for quick prototyping.
    // TODO: Replace with PostgreSQL full-text search (tsvector/tsquery) for ranking and better performance.
    List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(String title, String author);
}
