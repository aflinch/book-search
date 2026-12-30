package com.example.booksearch.controller;

import com.example.booksearch.dto.FieldError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for ApiExceptionHandler without starting a Spring context.
 */
class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();
    private final HttpServletRequest request = new MockHttpServletRequest("GET", "/api/books/search");

    @Test
    void constraintViolationReturnsProblemDetailWithFieldErrors() {
        Path path = mock(Path.class);
        when(path.toString()).thenReturn("searchBooks.page");
        @SuppressWarnings("unchecked")
        ConstraintViolation<Object> violation = mock(ConstraintViolation.class);
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn("must be greater than or equal to 0");

        ProblemDetail pd = handler.handleConstraintViolation(
                new ConstraintViolationException("invalid", Set.of(violation)), request);

        assertEquals(400, pd.getStatus());
        assertEquals("Bad Request", pd.getTitle());
        assertEquals("Request validation failed", pd.getDetail());
        assertEquals("/api/books/search", pd.getInstance().toString());
        assertEquals(List.of(new FieldError("page", "must be greater than or equal to 0")),
                pd.getProperties().get("fieldErrors"));
    }

    @Test
    void typeMismatchReturnsInvalidValueDetailAndFieldError() {
        ProblemDetail pd = handler.handleTypeMismatch(
                new MethodArgumentTypeMismatchException("bogus", null, "sort", null, null), request);

        assertEquals(400, pd.getStatus());
        assertEquals("Invalid value 'bogus' for parameter 'sort'", pd.getDetail());
        assertEquals(List.of(new FieldError("sort", "Invalid value")), pd.getProperties().get("fieldErrors"));
    }

    @Test
    void missingParamReturnsFieldError() {
        ProblemDetail pd = handler.handleMissingParam(
                new MissingServletRequestParameterException("q", "String"), request);

        assertEquals(400, pd.getStatus());
        assertEquals("Missing required parameter 'q'", pd.getDetail());
        assertEquals(List.of(new FieldError("q", "Required parameter is missing")), pd.getProperties().get("fieldErrors"));
    }

    @Test
    void responseStatusExceptionPreservesStatusAndReason() {
        ResponseStatusException ex = new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "sort=relevance is only valid for /api/books/search");

        ProblemDetail pd = handler.handleException(ex, request);

        assertEquals(400, pd.getStatus());
        assertEquals("sort=relevance is only valid for /api/books/search", pd.getDetail());
        assertEquals("/api/books/search", pd.getInstance().toString());
    }

    @Test
    void unexpectedExceptionReturnsGeneric500() {
        ProblemDetail pd = handler.handleException(new RuntimeException("secret stack detail"), request);

        assertEquals(500, pd.getStatus());
        assertEquals("Internal Server Error", pd.getTitle());
        assertEquals("An unexpected error occurred", pd.getDetail());
        assertEquals("/api/books/search", pd.getInstance().toString());
    }
}
