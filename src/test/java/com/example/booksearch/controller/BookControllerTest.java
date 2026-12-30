package com.example.booksearch.controller;

import com.example.booksearch.dto.BookResponse;
import com.example.booksearch.dto.BookSort;
import com.example.booksearch.dto.SearchResponse;
import com.example.booksearch.dto.SortDirection;
import com.example.booksearch.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @Test
    void listBooksReturnsStableSearchResponseShape() throws Exception {
        SearchResponse<BookResponse> response = new SearchResponse<>(
                List.of(new BookResponse(1L, "Clean Code", "Robert C. Martin", 2008,
                        "A handbook of agile software craftsmanship.")),
                0,
                20,
                1,
                1,
                false
        );
        when(bookService.findAll(0, 20, BookSort.id, SortDirection.asc)).thenReturn(response);

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(1))
                .andExpect(jsonPath("$.items[0].title").value("Clean Code"))
                .andExpect(jsonPath("$.items[0].author").value("Robert C. Martin"))
                .andExpect(jsonPath("$.totalItems").value(1));
    }

    @Test
    void listBooksPassesSortAndDirectionToService() throws Exception {
        when(bookService.findAll(0, 20, BookSort.title, SortDirection.desc))
                .thenReturn(new SearchResponse<>(List.of(), 0, 20, 0, 0, false));

        mockMvc.perform(get("/api/books")
                        .param("sort", "title")
                        .param("dir", "desc"))
                .andExpect(status().isOk());
    }

    @Test
    void searchBooksReturnsStableSearchResponseShape() throws Exception {
        SearchResponse<BookResponse> response = new SearchResponse<>(
                List.of(new BookResponse(1L, "Clean Code", "Robert C. Martin", 2008, "desc")),
                0,
                10,
                1,
                1,
                false
        );
        when(bookService.search("clean", "martin", 2008, 0, 10, BookSort.relevance, SortDirection.asc))
                .thenReturn(response);

        mockMvc.perform(get("/api/books/search")
                        .param("q", "clean")
                        .param("author", "martin")
                        .param("year", "2008")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].title").value("Clean Code"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.hasNext").value(false));
    }

    @Test
    void searchBooksPassesSortAndDirectionToService() throws Exception {
        when(bookService.search("clean", null, null, 0, 20, BookSort.year, SortDirection.desc))
                .thenReturn(new SearchResponse<>(List.of(), 0, 20, 0, 0, false));

        mockMvc.perform(get("/api/books/search")
                        .param("q", "clean")
                        .param("sort", "year")
                        .param("dir", "desc"))
                .andExpect(status().isOk());
    }

    @Test
    void validationErrorsReturnProblemDetailWithFieldErrors() throws Exception {
        mockMvc.perform(get("/api/books/search").param("q", "clean").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.detail").value("Request validation failed"))
                .andExpect(jsonPath("$.instance").value("/api/books/search"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("page"));

        mockMvc.perform(get("/api/books/search").param("q", "clean").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("size"));

        mockMvc.perform(get("/api/books/search").param("q", "clean").param("year", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("year"));

        mockMvc.perform(get("/api/books/search").param("q", "clean").param("sort", "bogus"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Invalid value 'bogus' for parameter 'sort'"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("sort"));

        mockMvc.perform(get("/api/books/search").param("q", "clean").param("dir", "sideways"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("dir"));

        mockMvc.perform(get("/api/books/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("q"));
    }

    @Test
    void relevanceSortOnListReturnsProblemDetail() throws Exception {
        when(bookService.findAll(0, 20, BookSort.relevance, SortDirection.asc))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "sort=relevance is only valid for /api/books/search"));

        mockMvc.perform(get("/api/books").param("sort", "relevance"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("sort=relevance is only valid for /api/books/search"))
                .andExpect(jsonPath("$.instance").value("/api/books"));
    }

    @Test
    void unknownPathReturns404ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.instance").value("/api/does-not-exist"));
    }
}
