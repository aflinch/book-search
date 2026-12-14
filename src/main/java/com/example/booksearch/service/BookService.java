package com.example.booksearch.service;

import com.example.booksearch.dto.BookResponse;
import com.example.booksearch.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<BookResponse> search(String query) {
        // TODO: Implement full-text search using PostgreSQL.
        // Start simple (e.g., ILIKE) then upgrade to tsvector/tsquery.
        throw new UnsupportedOperationException("TODO: implement search");
    }

    public List<BookResponse> findAll() {
        // TODO: Add pagination/sorting.
        throw new UnsupportedOperationException("TODO: implement listing");
    }
}
