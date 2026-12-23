package com.example.booksearch.dto;

/**
 * High-level dataset statistics returned by GET /api/insights/summary.
 * min/max publication year are nullable because an empty table has no year bounds.
 */
public record BookSummaryResponse(
        long totalBooks,
        Integer minPublicationYear,
        Integer maxPublicationYear,
        long distinctAuthors) {
}

