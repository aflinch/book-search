package com.example.booksearch.service;

import com.example.booksearch.dto.BookResponse;
import com.example.booksearch.dto.SearchResponse;
import com.example.booksearch.model.Book;
import com.example.booksearch.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void searchReturnsEmptyResponseWhenQueryIsBlank() {
        SearchResponse<BookResponse> response = bookService.search("   ", null, null, 0, 20);

        assertEquals(List.of(), response.getItems());
        assertEquals(0, response.getTotalItems());
        assertEquals(0, response.getTotalPages());
        assertFalse(response.isHasNext());
        verify(bookRepository, never()).searchFullText(any(), any(), any(), any());
    }

    @Test
    void searchTrimsInputsAndMapsPageToSearchResponse() {
        Book book = new Book();
        book.setTitle("Clean Code");
        book.setAuthor("Robert C. Martin");
        book.setPublicationYear(2008);
        book.setDescription("A handbook of agile software craftsmanship.");

        Page<Book> page = new PageImpl<>(List.of(book), PageRequest.of(0, 10), 1);
        when(bookRepository.searchFullText(eq("clean code"), eq("Martin"), eq(2008), any())).thenReturn(page);

        SearchResponse<BookResponse> response = bookService.search("  clean code  ", " Martin ", 2008, 0, 10);

        assertEquals(1, response.getItems().size());
        assertEquals("Clean Code", response.getItems().get(0).getTitle());
        assertEquals(0, response.getPage());
        assertEquals(10, response.getSize());
        assertEquals(1, response.getTotalItems());
        assertEquals(1, response.getTotalPages());
        assertFalse(response.isHasNext());
        verify(bookRepository).searchFullText(eq("clean code"), eq("Martin"), eq(2008), eq(PageRequest.of(0, 10)));
    }

    @Test
    void searchPassesNullAuthorWhenAuthorFilterIsBlank() {
        Page<Book> page = new PageImpl<>(List.of(), PageRequest.of(1, 5), 0);
        when(bookRepository.searchFullText(eq("java"), isNull(), isNull(), any())).thenReturn(page);

        SearchResponse<BookResponse> response = bookService.search("java", "   ", null, 1, 5);

        assertTrue(response.getItems().isEmpty());
        assertEquals(1, response.getPage());
        assertEquals(5, response.getSize());
        verify(bookRepository).searchFullText(eq("java"), isNull(), isNull(), eq(PageRequest.of(1, 5)));
    }
}
