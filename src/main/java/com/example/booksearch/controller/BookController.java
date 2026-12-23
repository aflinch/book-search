package com.example.booksearch.controller;

import com.example.booksearch.dto.BookResponse;
import com.example.booksearch.dto.SearchResponse;
import com.example.booksearch.service.BookService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST endpoints for listing and searching books.
 * Base path: /api/books
 */
@Validated
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // GET /api/books
    @GetMapping
    public SearchResponse<BookResponse> listBooks(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return bookService.findAll(page, size);
    }

    // GET /api/books/search?q=...&author=...&year=...&page=...&size=...
    @GetMapping("/search")
    public SearchResponse<BookResponse> searchBooks(
            @RequestParam(name = "q") @NotBlank String query,
            @RequestParam(name = "author", required = false) String author,
            @RequestParam(name = "year", required = false) Integer year,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        // Validation annotations on page/size reject bad paging values early.
        // Delegates to the service; service maps repository results into the stable SearchResponse shape.
        return bookService.search(query, author, year, page, size);
    }
}
