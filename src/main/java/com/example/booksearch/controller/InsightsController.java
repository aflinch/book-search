package com.example.booksearch.controller;

import com.example.booksearch.dto.BookSummaryResponse;
import com.example.booksearch.dto.TopAuthorResponse;
import com.example.booksearch.dto.YearCountResponse;
import com.example.booksearch.service.InsightsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST endpoints for dataset insights/aggregations.
 * Base path: /api/insights
 */
@RestController
@RequestMapping("/api/insights")
public class InsightsController {
    private final InsightsService insightsService;

    public InsightsController(InsightsService insightsService) {
        this.insightsService = insightsService;
    }

    // GET /api/insights/summary -> total books, year bounds, distinct authors.
    @GetMapping("/summary")
    public BookSummaryResponse summary() {
        return insightsService.getSummary();
    }

    // GET /api/insights/publication-years -> counts per year, ordered ascending.
    @GetMapping("/publication-years")
    public List<YearCountResponse> publicationYears() {
        return insightsService.getPublicationYearCounts();
    }

    // GET /api/insights/top-authors?limit=10 -> most prolific authors, limit clamped in the service.
    @GetMapping("/top-authors")
    public List<TopAuthorResponse> topAuthors(@RequestParam(defaultValue = "10") int limit) {
        return insightsService.getTopAuthors(limit);
    }
}
