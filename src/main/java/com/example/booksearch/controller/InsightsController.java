package com.example.booksearch.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/insights")
public class InsightsController {

    // TODO: Inject a service/repository and implement insight endpoints.
    // Suggested endpoints:
    // GET /api/insights/publication-years  -> counts per year
    // GET /api/insights/top-authors        -> authors with most books
    // GET /api/insights/summary            -> basic dataset stats

    @GetMapping("/summary")
    public Object summary() {
        // TODO: Return real metrics.
        return java.util.Map.of("status", "TODO", "message", "Implement insights endpoints");
    }
}
