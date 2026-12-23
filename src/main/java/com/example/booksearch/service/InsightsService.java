package com.example.booksearch.service;

import com.example.booksearch.dto.BookSummaryResponse;
import com.example.booksearch.dto.TopAuthorResponse;
import com.example.booksearch.dto.YearCountResponse;
import com.example.booksearch.repository.BookRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Business logic for dataset insights; delegates aggregation queries to the repository.
 */
@Service
public class InsightsService {
    private final BookRepository bookRepository;

    // Constructor injection keeps dependencies explicit and test-friendly.
    public InsightsService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public BookSummaryResponse getSummary() {
        return bookRepository.getBookSummary();
    }

    public List<YearCountResponse> getPublicationYearCounts() {
        return bookRepository.countBooksByPublicationYear();
    }

    public List<TopAuthorResponse> getTopAuthors(int limit) {
        // Clamp to avoid unbounded or zero-size queries from untrusted request params.
        int safeLimit = Math.clamp(limit, 1, 100);
        return bookRepository.findTopAuthors(PageRequest.of(0, safeLimit));
    }
}
