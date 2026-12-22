package com.example.booksearch.controller;

import com.example.booksearch.dto.BookResponse;
import com.example.booksearch.service.BookService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST endpoints for listing and searching books.
 * Base path: /api/books
 */
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // GET /api/books
    @GetMapping
    public List<BookResponse> listBooks() {
        // TODO: Replace with paginated response (page/size/sort).
        return bookService.findAll();
    }

    // GET /api/books/search?q=...
    @GetMapping("/search")
    public List<BookResponse> searchBooks(@RequestParam(name = "q") String query) {
        // Full-text search is implemented in the repository/service; add validation/filters next.
        return bookService.search(query);
    }
}
