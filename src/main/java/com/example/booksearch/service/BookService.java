package com.example.booksearch.service;

import com.example.booksearch.dto.BookResponse;
import com.example.booksearch.model.Book;
import com.example.booksearch.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<BookResponse> findAll() {
        return bookRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<BookResponse> search(String query) {
        // TODO: Implement full-text search using PostgreSQL.
        // Start simple (e.g., ILIKE) then upgrade to tsvector/tsquery.
        throw new UnsupportedOperationException("TODO: implement search");
    }

    private BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getPublicationYear(),
                book.getDescription());
    }


}
