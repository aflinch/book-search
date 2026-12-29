package com.example.booksearch.dto;

/**
 * Sort direction for {@code dir} query params: sql() for native SQL, spring() for JPA Sort.
 */
public enum SortDirection {
    asc("ASC", org.springframework.data.domain.Sort.Direction.ASC),
    desc("DESC", org.springframework.data.domain.Sort.Direction.DESC);

    private final String sql;
    private final org.springframework.data.domain.Sort.Direction spring;

    SortDirection(String sql, org.springframework.data.domain.Sort.Direction spring) {
        this.sql = sql;
        this.spring = spring;
    }

    public String sql() {
        return sql;
    }

    public org.springframework.data.domain.Sort.Direction spring() {
        return spring;
    }
}
