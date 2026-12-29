package com.example.booksearch.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookSortTest {

    @Test
    void toPropertyMapsListSortKeysToEntityProperties() {
        assertEquals("id", BookSort.id.toProperty());
        assertEquals("title", BookSort.title.toProperty());
        assertEquals("author", BookSort.author.toProperty());
        assertEquals("publicationYear", BookSort.year.toProperty());
    }

    @Test
    void toPropertyRejectsRelevance() {
        assertThrows(IllegalArgumentException.class, () -> BookSort.relevance.toProperty());
    }

    @Test
    void orderByUsesWhitelistedSqlFragments() {
        assertEquals("ts_rank(search_vector, plainto_tsquery('english', CAST(:q AS TEXT))) DESC",
                BookSort.relevance.orderBy(SortDirection.asc));
        assertEquals("ts_rank(search_vector, plainto_tsquery('english', CAST(:q AS TEXT))) DESC",
                BookSort.relevance.orderBy(SortDirection.desc));
        assertEquals("LOWER(title) ASC NULLS LAST", BookSort.title.orderBy(SortDirection.asc));
        assertEquals("LOWER(title) DESC NULLS LAST", BookSort.title.orderBy(SortDirection.desc));
        assertEquals("LOWER(author) ASC NULLS LAST", BookSort.author.orderBy(SortDirection.asc));
        assertEquals("publication_year DESC NULLS LAST", BookSort.year.orderBy(SortDirection.desc));
        assertEquals("id ASC", BookSort.id.orderBy(SortDirection.asc));
        assertEquals("id DESC", BookSort.id.orderBy(SortDirection.desc));
    }
}
