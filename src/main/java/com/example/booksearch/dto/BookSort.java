package com.example.booksearch.dto;

public enum BookSort {
    relevance, title, author, year, id;

    public String toProperty() {
        return switch (this) {
            case id -> "id";
            case title -> "title";
            case author -> "author";
            case year -> "publicationYear";
            case relevance -> throw new IllegalArgumentException("relevance is search-only");
        };
    }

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
