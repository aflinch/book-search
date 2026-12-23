package com.example.booksearch.dto;

/**
 * Author and their book count, ordered by count descending (GET /api/insights/top-authors).
 */
public record TopAuthorResponse(String author, long bookCount) {
}
