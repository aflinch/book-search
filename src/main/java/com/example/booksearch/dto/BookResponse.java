package com.example.booksearch.dto;

/**
 * API response shape for book data.
 * Separates the API contract from the JPA entity.
 */
public class BookResponse {
    private Long id;
    private String title;
    private String author;
    private Integer publicationYear;
    private String description;

    // TODO: Map from Book entity (manually or with a mapper) in a dedicated mapper class if this grows.

    // Default constructor for JSON serialization frameworks.
    public BookResponse() {
    }

    public BookResponse(Long id, String title, String author, Integer publicationYear, String description) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public Integer getPublicationYear() {
        return publicationYear;
    }

    public String getDescription() {
        return description;
    }
}
