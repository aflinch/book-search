package com.example.booksearch.dto;

/**
 * Whitelisted sort keys for book queries. Constant names are lowercase so they bind
 * directly to the {@code sort} query parameter without a custom converter.
 */
public enum BookSort {
    relevance, title, author, year, id;

    // Maps a sort key to the JPA entity property used by Spring Data Sort on /api/books.
    public String toProperty() {
        return switch (this) {
            case id -> "id";
            case title -> "title";
            case author -> "author";
            case year -> "publicationYear";
            case relevance -> throw new IllegalArgumentException("relevance is search-only");
        };
    }

    // Maps a sort key to a fixed SQL ORDER BY fragment for the native FTS query.
    // Only enum values reach this method, so request input never becomes raw SQL.
    public String orderBy(SortDirection dir) {
        return switch (this) {
            case relevance -> "ts_rank(search_vector, plainto_tsquery('english', CAST(:q AS TEXT))) DESC";
            case title -> "LOWER(title) " + dir.sql() + " NULLS LAST";
            case author -> "LOWER(author) " + dir.sql() + " NULLS LAST";
            case year -> "publication_year " + dir.sql() + " NULLS LAST";
            case id -> "id " + dir.sql();
        };
    }
}
