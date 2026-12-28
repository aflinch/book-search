-- Migration for databases created before search_vector became a generated column.
-- Converts the manually refreshed column into a GENERATED ALWAYS ... STORED column.
-- Run once against an existing database:
--   docker exec -i book-search-db psql -v ON_ERROR_STOP=1 -U booksearch -d booksearch \
--     < src/main/resources/db/migrations/002-generated-search-vector.sql

BEGIN;

ALTER TABLE books DROP COLUMN IF EXISTS search_vector;

ALTER TABLE books ADD COLUMN search_vector tsvector GENERATED ALWAYS AS (
    setweight(to_tsvector('english', coalesce(title, '')), 'A') ||
    setweight(to_tsvector('english', coalesce(author, '')), 'B') ||
    setweight(to_tsvector('english', coalesce(description, '')), 'C')
) STORED;

CREATE INDEX IF NOT EXISTS idx_books_search_vector ON books USING GIN (search_vector);

COMMIT;
