package com.example.booksearch.service;

import com.example.booksearch.dto.BookResponse;
import com.example.booksearch.model.Book;
import com.example.booksearch.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Business logic for listing and searching books.
 * Controllers call this service; the service talks to the repository and maps entities to DTOs.
 */
@Service
public class BookService {

    private final BookRepository bookRepository;

    // Constructor injection keeps dependencies explicit and test-friendly.
    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<BookResponse> findAll() {
        // TODO: Add pagination/sorting (e.g., Pageable) for larger datasets.
        return bookRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<BookResponse> search(String query) {
        // Guard against empty searches; controller validation can be added later.
        if (query == null || query.isBlank()) {
            return List.of();
        }
        // Uses PostgreSQL FTS (search_vector + plainto_tsquery) via a native query.
        return bookRepository
                .searchFullText(query.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Centralized entity -> API DTO mapping.
    private BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getPublicationYear(),
                book.getDescription());
    }
}
