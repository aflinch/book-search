package com.example.booksearch.dto;

// One field-level validation error included in API error responses.
public record FieldError(String field, String message) {}
