package com.example.booksearch.service;

import com.example.booksearch.dto.BookResponse;
import com.example.booksearch.dto.BookSort;
import com.example.booksearch.dto.SearchResponse;
import com.example.booksearch.dto.SortDirection;
import com.example.booksearch.model.Book;
import com.example.booksearch.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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

    public SearchResponse<BookResponse> findAll(int page, int size, BookSort sort, SortDirection dir) {
        // Relevance ranking only exists for full-text search, not for a plain table listing.
        if (sort == BookSort.relevance) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sort=relevance is only valid for /api/books/search");
        }

        // id ASC breaks ties so pagination stays stable when sort values repeat.
        Sort order = Sort.by(dir.spring(), sort.toProperty()).and(Sort.by(Sort.Direction.ASC, "id"));
        Page<BookResponse> result = bookRepository.findAll(PageRequest.of(page, size, order)).map(this::toResponse);
        return new SearchResponse<>(result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(), result.hasNext());
    }

    public SearchResponse<BookResponse> search(String query, String author, Integer year, int page, int size, BookSort sort, SortDirection dir) {
        // Guard against empty searches so we don't run an unnecessary DB query.
        if (query == null || query.isBlank()) {
            return new SearchResponse<>(List.of(), page, size, 0, 0, false);
        }

        // Normalize inputs before passing them to the repository query.
        String q = query.trim();
        String authorFilter = (author == null || author.isBlank()) ? null : author.trim();

        // Uses PostgreSQL FTS (search_vector + plainto_tsquery) via the custom repository fragment.
        // The fragment applies whitelisted sorting and returns a Spring Page; we map it to SearchResponse.
        Page<BookResponse> result = bookRepository
                .searchFullText(q, authorFilter, year, sort, dir, page, size)
                .map(this::toResponse);

        return new SearchResponse<>(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.hasNext());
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
