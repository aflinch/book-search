package com.example.booksearch.dto;

import java.util.List;

/**
 * Stable API response for paginated search results.
 * Wraps result items with pagination metadata so the API shape is controlled by this project.
 */
public class SearchResponse<T> {

    private List<T> items;
    private int page;
    private int size;
    private long totalItems;
    private int totalPages;
    private boolean hasNext;

    // Default constructor for JSON serialization frameworks.
    public SearchResponse() {
    }

    public SearchResponse(List<T> items, int page, int size, long totalItems, int totalPages, boolean hasNext) {
        this.items = items;
        this.page = page;
        this.size = size;
        this.totalItems = totalItems;
        this.totalPages = totalPages;
        this.hasNext = hasNext;
    }

    public List<T> getItems() {
        return items;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotalItems() {
        return totalItems;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isHasNext() {
        return hasNext;
    }
}
