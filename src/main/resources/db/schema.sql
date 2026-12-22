-- PostgreSQL schema for the book search project.
-- This is a starter schema: review and adapt it to the dataset you choose.

CREATE TABLE IF NOT EXISTS books (
    id BIGSERIAL PRIMARY KEY,
    title TEXT NOT NULL,
    author TEXT,
    publication_year INTEGER,
    description TEXT,
    -- Precomputed tsvector used for PostgreSQL full-text search (optional but recommended).
    search_vector tsvector
);

-- Basic indexes for filtering/sorting.
CREATE INDEX IF NOT EXISTS idx_books_publication_year ON books (publication_year);
CREATE INDEX IF NOT EXISTS idx_books_author ON books (author);

-- Full-text search index (requires search_vector to be populated/maintained).
CREATE INDEX IF NOT EXISTS idx_books_search_vector ON books USING GIN (search_vector);

-- Example: populate/refresh the search_vector (run after loading data).
-- Weight title highest (A), then author (B), then description (C).
-- UPDATE books
-- SET search_vector =
--     setweight(to_tsvector('english', coalesce(title, '')), 'A') ||
--     setweight(to_tsvector('english', coalesce(author, '')), 'B') ||
--     setweight(to_tsvector('english', coalesce(description, '')), 'C');

-- Example full-text search query (ranked by relevance):
-- SELECT id, title, author, publication_year
-- FROM books
-- WHERE search_vector @@ plainto_tsquery('english', :query)
-- ORDER BY ts_rank(search_vector, plainto_tsquery('english', :query)) DESC
-- LIMIT 20;
