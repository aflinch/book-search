package com.example.booksearch;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class BookSearchApplicationTests {

    @Test
    void placeholder() {
        // Keep this lightweight (no Spring context) so tests run without a database.
        // Real coverage lives in controller/service unit tests; add @SpringBootTest integration tests later.
        assertTrue(true);
    }
}
