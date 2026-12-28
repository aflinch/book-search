#!/usr/bin/env bash
set -euo pipefail

# Loads a prepared CSV into PostgreSQL and refreshes the full-text search vector.
# Expected CSV columns (with header): title,author,publication_year,description
#
# Usage:
#   ./scripts/load-data.sh [path/to/books.csv]   # defaults to data/books.csv
#
# Prereqs:
#   - Docker container `book-search-db` running (docker compose up -d)
#   - Prepared CSV from scripts/prepare-gutenberg.py

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CSV_PATH="${1:-$ROOT_DIR/data/books.csv}"

if [ ! -f "$CSV_PATH" ]; then
  echo "File not found: $CSV_PATH"
  echo "Run scripts/download-data.sh and scripts/prepare-gutenberg.py first."
  exit 1
fi

# Copy the file into the container so psql can read it locally.
echo "Copying $CSV_PATH into container..."
docker cp "$CSV_PATH" book-search-db:/tmp/books.csv

# Load rows with \copy (client-side); search_vector is computed automatically by Postgres.
echo "Loading data into books table..."
docker exec -i book-search-db psql -v ON_ERROR_STOP=1 -U booksearch -d booksearch <<'SQL'
BEGIN;

\copy books(title,author,publication_year,description) FROM '/tmp/books.csv' WITH (FORMAT csv, HEADER true);

COMMIT;

SELECT count(*) AS total_books,
       count(search_vector) AS indexed_books,
       min(publication_year) AS min_year,
       max(publication_year) AS max_year
FROM books;
SQL

echo "Done."
