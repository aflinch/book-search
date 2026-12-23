package com.example.booksearch.controller;

import com.example.booksearch.dto.BookSummaryResponse;
import com.example.booksearch.dto.TopAuthorResponse;
import com.example.booksearch.dto.YearCountResponse;
import com.example.booksearch.service.InsightsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MockMvc slice tests for the /api/insights response shapes.
 */
@WebMvcTest(InsightsController.class)
class InsightsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InsightsService insightsService;

    @Test
    void summaryReturnsBookSummaryResponse() throws Exception {
        when(insightsService.getSummary()).thenReturn(new BookSummaryResponse(3, 1997, 2008, 2));

        mockMvc.perform(get("/api/insights/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalBooks").value(3))
                .andExpect(jsonPath("$.minPublicationYear").value(1997))
                .andExpect(jsonPath("$.maxPublicationYear").value(2008))
                .andExpect(jsonPath("$.distinctAuthors").value(2));
    }

    @Test
    void publicationYearsReturnsYearCountList() throws Exception {
        when(insightsService.getPublicationYearCounts()).thenReturn(List.of(
                new YearCountResponse(1997, 1),
                new YearCountResponse(2008, 2)));

        mockMvc.perform(get("/api/insights/publication-years"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].year").value(1997))
                .andExpect(jsonPath("$[0].bookCount").value(1))
                .andExpect(jsonPath("$[1].year").value(2008))
                .andExpect(jsonPath("$[1].bookCount").value(2));
    }

    @Test
    void topAuthorsUsesDefaultLimit() throws Exception {
        when(insightsService.getTopAuthors(10)).thenReturn(List.of(
                new TopAuthorResponse("Robert C. Martin", 2)));

        mockMvc.perform(get("/api/insights/top-authors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].author").value("Robert C. Martin"))
                .andExpect(jsonPath("$[0].bookCount").value(2));
        verify(insightsService).getTopAuthors(10);
    }

    @Test
    void topAuthorsPassesCustomLimit() throws Exception {
        when(insightsService.getTopAuthors(3)).thenReturn(List.of());

        mockMvc.perform(get("/api/insights/top-authors").param("limit", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        verify(insightsService).getTopAuthors(3);
    }
}
