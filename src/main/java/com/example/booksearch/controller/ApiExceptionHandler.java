package com.example.booksearch.controller;

import com.example.booksearch.dto.FieldError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.util.List;

/**
 * Maps API validation, framework, and domain errors to RFC 7807 ProblemDetail responses.
 * Parameter-level failures also include a fieldErrors array with field names for clients.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    // @Validated method-parameter constraints (e.g., @Min(0) on page) surface as ConstraintViolationException.
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        List<FieldError> fieldErrors = ex.getConstraintViolations().stream()
                .map(v -> {
                    String path = v.getPropertyPath().toString();
                    int dot = path.lastIndexOf('.');
                    String field = dot >= 0 ? path.substring(dot + 1) : path;
                    return new FieldError(field, v.getMessage());
                })
                .toList();
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "Request validation failed", request);
        pd.setProperty("fieldErrors", fieldErrors);
        return pd;
    }

    // Invalid enum values (sort/dir) or non-numeric params arrive as MethodArgumentTypeMismatchException.
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String detail = "Invalid value '" + ex.getValue() + "' for parameter '" + ex.getName() + "'";
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, detail, request);
        pd.setProperty("fieldErrors", List.of(new FieldError(ex.getName(), "Invalid value")));
        return pd;
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingParam(MissingServletRequestParameterException ex, HttpServletRequest request) {
        String detail = "Missing required parameter '" + ex.getParameterName() + "'";
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, detail, request);
        pd.setProperty("fieldErrors", List.of(new FieldError(ex.getParameterName(), "Required parameter is missing")));
        return pd;
    }

    // Covers ResponseStatusException (e.g., sort=relevance on /api/books), 404, 405, and other Spring MVC errors.
    // Anything else is logged server-side without leaking internal details to API clients.
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleException(Exception ex, HttpServletRequest request) {
        if (ex instanceof ErrorResponse errorResponse) {
            ProblemDetail body = errorResponse.getBody();
            String detail = body.getDetail() != null ? body.getDetail() : errorResponse.getStatusCode().toString();
            return problem(errorResponse.getStatusCode(), detail, request);
        }
        log.error("Unhandled exception for {} {}", request.getMethod(), request.getRequestURI(), ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", request);
    }

    private ProblemDetail problem(HttpStatusCode status, String detail, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(status instanceof HttpStatus httpStatus ? httpStatus.getReasonPhrase() : status.toString());
        pd.setInstance(URI.create(request.getRequestURI()));
        return pd;
    }
}
