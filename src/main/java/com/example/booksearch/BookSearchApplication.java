package com.example.booksearch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Application entry point.
 * Boots the Spring context and exposes REST endpoints under /api.
 */
@SpringBootApplication
public class BookSearchApplication {

    public static void main(String[] args) {
        // Starts the embedded web server and initializes Spring components.
        SpringApplication.run(BookSearchApplication.class, args);
    }
}
