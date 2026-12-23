package com.example.booksearch.controller;

import com.example.booksearch.dto.BookResponse;
import com.example.booksearch.dto.SearchResponse;
import com.example.booksearch.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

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
        when(bookService.findAll(0, 20)).thenReturn(response);

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(1))
                .andExpect(jsonPath("$.items[0].title").value("Clean Code"))
                .andExpect(jsonPath("$.items[0].author").value("Robert C. Martin"))
                .andExpect(jsonPath("$.totalItems").value(1));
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
        when(bookService.search("clean", "martin", 2008, 0, 10)).thenReturn(response);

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
    void searchBooksRejectsInvalidPagingParams() throws Exception {
        mockMvc.perform(get("/api/books/search")
                        .param("q", "clean")
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());
    }
}
