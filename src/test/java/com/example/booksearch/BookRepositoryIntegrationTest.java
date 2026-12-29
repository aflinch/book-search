package com.example.booksearch;

import com.example.booksearch.dto.BookSort;
import com.example.booksearch.dto.BookSummaryResponse;
import com.example.booksearch.dto.SortDirection;
import com.example.booksearch.dto.TopAuthorResponse;
import com.example.booksearch.dto.YearCountResponse;
import com.example.booksearch.model.Book;
import com.example.booksearch.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests that exercise the real PostgreSQL FTS query, generated search_vector column,
 * and aggregation queries against a disposable Docker container.
 */
@Testcontainers
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=none")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(scripts = "classpath:db/schema.sql")
class BookRepositoryIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @Autowired
    private BookRepository bookRepository;

    @BeforeEach
    void seed() {
        bookRepository.saveAll(List.of(
                book("Clean Code", "Robert C. Martin", 2008, "A handbook of agile software craftsmanship."),
                book("The Pragmatic Programmer", "Andrew Hunt, David Thomas", 1999, "Practical advice for software developers."),
                book("Designing Data-Intensive Applications", "Martin Kleppmann", 2017, "Deep dive into data systems."),
                book("Clean Architecture", "Robert C. Martin", 2017, "A craftsperson's guide to software structure.")
        ));
        bookRepository.flush();
    }

    @Test
    void generatedSearchVectorIsPopulatedAutomatically() {
        Long nullVectors = bookRepository.countNullSearchVectors();

        assertEquals(0L, nullVectors);
    }

    @Test
    void searchFullTextFiltersAndRanksResults() {
        Page<Book> page = bookRepository.searchFullText(
                "clean", "Martin", 2008, BookSort.relevance, SortDirection.desc, 0, 10);

        assertEquals(1, page.getTotalElements());
        assertEquals("Clean Code", page.getContent().get(0).getTitle());
    }

    @Test
    void searchFullTextSupportsPagination() {
        Page<Book> page = bookRepository.searchFullText(
                "clean", "Martin", null, BookSort.relevance, SortDirection.desc, 0, 1);

        assertEquals(2, page.getTotalElements());
        assertEquals(2, page.getTotalPages());
        assertEquals(1, page.getContent().size());
        assertTrue(page.hasNext());
    }

    @Test
    void searchFullTextSortsByTitleAndYear() {
        Page<Book> byTitle = bookRepository.searchFullText(
                "clean", null, null, BookSort.title, SortDirection.asc, 0, 10);

        assertEquals(List.of("Clean Architecture", "Clean Code"),
                byTitle.getContent().stream().map(Book::getTitle).toList());

        Page<Book> byYear = bookRepository.searchFullText(
                "clean", null, null, BookSort.year, SortDirection.desc, 0, 10);

        assertEquals(List.of(2017, 2008),
                byYear.getContent().stream().map(Book::getPublicationYear).toList());
    }

    @Test
    void summaryComputesTotalsYearBoundsAndDistinctAuthors() {
        BookSummaryResponse summary = bookRepository.getBookSummary();

        assertEquals(4, summary.totalBooks());
        assertEquals(1999, summary.minPublicationYear());
        assertEquals(2017, summary.maxPublicationYear());
        assertEquals(3, summary.distinctAuthors());
    }

    @Test
    void publicationYearHistogramAndTopAuthorsAggregateCorrectly() {
        List<YearCountResponse> years = bookRepository.countBooksByPublicationYear();
        List<TopAuthorResponse> topAuthors = bookRepository.findTopAuthors(PageRequest.of(0, 2));

        assertEquals(3, years.size());
        assertEquals(new YearCountResponse(1999, 1), years.get(0));
        assertEquals(new YearCountResponse(2017, 2), years.get(2));
        assertEquals(2, topAuthors.size());
        assertEquals(new TopAuthorResponse("Robert C. Martin", 2), topAuthors.get(0));
    }

    private Book book(String title, String author, Integer year, String description) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setPublicationYear(year);
        book.setDescription(description);
        return book;
    }
}
