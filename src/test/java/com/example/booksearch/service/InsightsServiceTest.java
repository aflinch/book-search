package com.example.booksearch.service;

import com.example.booksearch.dto.BookSummaryResponse;
import com.example.booksearch.dto.TopAuthorResponse;
import com.example.booksearch.dto.YearCountResponse;
import com.example.booksearch.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for insight delegation and top-author limit clamping (no database needed).
 */
@ExtendWith(MockitoExtension.class)
class InsightsServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private InsightsService insightsService;

    @Test
    void getSummaryReturnsRepositoryAggregation() {
        BookSummaryResponse summary = new BookSummaryResponse(3, 1997, 2008, 2);
        when(bookRepository.getBookSummary()).thenReturn(summary);

        assertEquals(summary, insightsService.getSummary());
        verify(bookRepository).getBookSummary();
    }

    @Test
    void getPublicationYearCountsReturnsRepositoryAggregation() {
        List<YearCountResponse> counts = List.of(
                new YearCountResponse(1997, 1),
                new YearCountResponse(2008, 2));
        when(bookRepository.countBooksByPublicationYear()).thenReturn(counts);

        assertEquals(counts, insightsService.getPublicationYearCounts());
        verify(bookRepository).countBooksByPublicationYear();
    }

    @Test
    void getTopAuthorsUsesRequestedLimitWithinBounds() {
        List<TopAuthorResponse> authors = List.of(new TopAuthorResponse("Robert C. Martin", 2));
        when(bookRepository.findTopAuthors(PageRequest.of(0, 5))).thenReturn(authors);

        assertEquals(authors, insightsService.getTopAuthors(5));
        verify(bookRepository).findTopAuthors(PageRequest.of(0, 5));
    }

    @Test
    void getTopAuthorsClampsLimitToAllowedRange() {
        insightsService.getTopAuthors(0);
        insightsService.getTopAuthors(-3);
        insightsService.getTopAuthors(500);

        verify(bookRepository, times(2)).findTopAuthors(PageRequest.of(0, 1));
        verify(bookRepository).findTopAuthors(PageRequest.of(0, 100));
    }
}
