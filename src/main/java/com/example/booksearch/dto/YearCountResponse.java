package com.example.booksearch.dto;

/**
 * One bucket of the publication-year histogram (GET /api/insights/publication-years).
 */
public record YearCountResponse(Integer year, long bookCount) {
}
