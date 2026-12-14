package com.example.booksearch.controller;

import com.example.booksearch.dto.BookResponse;
import com.example.booksearch.service.BookService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<BookResponse> listBooks() {
        // TODO: Replace with paginated response.
        return bookService.findAll();
    }

    @GetMapping("/search")
    public List<BookResponse> searchBooks(@RequestParam(name = "q") String query) {
        // TODO: Add validation, pagination, and optional filters (year, author).
        return bookService.search(query);
    }
}
