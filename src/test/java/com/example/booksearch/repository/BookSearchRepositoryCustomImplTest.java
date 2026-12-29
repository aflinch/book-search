package com.example.booksearch.repository;

import com.example.booksearch.dto.BookSort;
import com.example.booksearch.dto.SortDirection;
import com.example.booksearch.model.Book;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookSearchRepositoryCustomImplTest {

    @Mock
    private EntityManager em;

    @Test
    void searchFullTextAppliesWhitelistedOrderByAndPaginates() {
        Query contentQuery = mock(Query.class, RETURNS_SELF);
        Query countQuery = mock(Query.class, RETURNS_SELF);
        Book book = new Book();
        book.setTitle("Clean Code");
        when(contentQuery.getResultList()).thenReturn(List.of(book));
        when(countQuery.getSingleResult()).thenReturn(12L);
        when(em.createNativeQuery(
                argThat((String sql) -> sql != null && sql.contains("ORDER BY LOWER(title) ASC NULLS LAST, id ASC")),
                eq(Book.class))).thenReturn(contentQuery);
        when(em.createNativeQuery(
                argThat((String sql) -> sql != null && sql.startsWith("SELECT count(*)")),
                eq(Long.class))).thenReturn(countQuery);

        BookSearchRepositoryCustomImpl repo = new BookSearchRepositoryCustomImpl(em);
        Page<Book> page = repo.searchFullText("clean", "Martin", 2008,
                BookSort.title, SortDirection.asc, 1, 5);

        assertEquals(1, page.getContent().size());
        assertEquals("Clean Code", page.getContent().get(0).getTitle());
        assertEquals(12, page.getTotalElements());
        assertEquals(3, page.getTotalPages());
        assertEquals(1, page.getNumber());
        assertEquals(5, page.getSize());

        verify(contentQuery).setParameter("q", "clean");
        verify(contentQuery).setParameter("author", "Martin");
        verify(contentQuery).setParameter("year", 2008);
        verify(contentQuery).setFirstResult(5);
        verify(contentQuery).setMaxResults(5);
        verify(countQuery).setParameter("q", "clean");
        verify(countQuery).setParameter("author", "Martin");
        verify(countQuery).setParameter("year", 2008);
    }

    @Test
    void searchFullTextCastsNullableFiltersAndKeepsRelevanceDescending() {
        Query contentQuery = mock(Query.class, RETURNS_SELF);
        Query countQuery = mock(Query.class, RETURNS_SELF);
        when(contentQuery.getResultList()).thenReturn(List.of());
        when(countQuery.getSingleResult()).thenReturn(0L);
        when(em.createNativeQuery(anyString(), eq(Book.class))).thenReturn(contentQuery);
        when(em.createNativeQuery(
                argThat((String sql) -> sql != null && sql.startsWith("SELECT count(*)")),
                eq(Long.class))).thenReturn(countQuery);

        BookSearchRepositoryCustomImpl repo = new BookSearchRepositoryCustomImpl(em);
        Page<Book> page = repo.searchFullText("clean", null, null,
                BookSort.relevance, SortDirection.asc, 0, 10);

        assertTrue(page.isEmpty());
        assertEquals(0, page.getTotalElements());

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        verify(em).createNativeQuery(sqlCaptor.capture(), eq(Book.class));
        String sql = sqlCaptor.getValue();
        assertTrue(sql.contains("CAST(:q AS TEXT)"));
        assertTrue(sql.contains("CAST(:author AS TEXT) IS NULL"));
        assertTrue(sql.contains("CAST(:year AS INTEGER) IS NULL"));
        assertTrue(sql.contains("ORDER BY ts_rank(search_vector, plainto_tsquery('english', CAST(:q AS TEXT))) DESC, id ASC"));

        verify(contentQuery).setParameter("author", null);
        verify(contentQuery).setParameter("year", null);
    }
}
