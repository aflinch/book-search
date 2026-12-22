package com.example.booksearch.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA entity mapped to the "books" table.
 * Keep this in sync with src/main/resources/db/schema.sql.
 */
@Entity
@Table(name = "books")
public class Book {

    // Database-generated primary key (BIGSERIAL).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Book title; required in both the entity and the schema.
    @Column(nullable = false)
    private String title;

    // Author name(s) as a simple string for the starter model.
    private String author;

    // Publication year; mapped explicitly because the column uses snake_case.
    @Column(name = "publication_year")
    private Integer publicationYear;

    // Longer free-form text; mapped to TEXT for flexibility.
    @Column(columnDefinition = "text")
    private String description;

    // TODO: Add any additional fields you need (isbn, subjects, language, etc.).
    // TODO: Add constructors/getters/setters or use Lombok if you choose to add it.
    // NOTE: schema.sql includes a search_vector column for PostgreSQL FTS; add a mapping here if you want to access it in JPA.

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public Integer getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(Integer publicationYear) {
        this.publicationYear = publicationYear;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
