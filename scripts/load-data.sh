#!/usr/bin/env bash
set -euo pipefail

# Starter script for loading a downloaded dataset into PostgreSQL.
# Adapt the COPY command to match the dataset format you choose.
#
# Usage:
#   ./scripts/load-data.sh path/to/books.csv
#
# Prereqs:
#   - Docker container `book-search-db` running (docker compose up -d)
#   - A CSV with headers matching the columns you import

# Require a CSV path argument.
if [ $# -lt 1 ]; then
  echo "Usage: $0 <path-to-csv>"
  exit 1
fi

CSV_PATH="$1"
if [ ! -f "$CSV_PATH" ]; then
  echo "File not found: $CSV_PATH"
  exit 1
fi

# Copy the file into the container so psql can read it locally.
echo "Copying $CSV_PATH into container..."
docker cp "$CSV_PATH" book-search-db:/tmp/books.csv

# Load rows and refresh the search index data used by full-text search.
echo "Loading data into books table (edit columns to match your CSV)..."
docker exec -i book-search-db psql -U booksearch -d booksearch <<'SQL'
-- TODO: Adjust column list to match your dataset.
-- Example expects CSV columns: title,author,publication_year,description
\copy books(title,author,publication_year,description) FROM '/tmp/books.csv' WITH (FORMAT csv, HEADER true);

-- Refresh full-text search vector after import.
-- Re-run this whenever book text fields change.
UPDATE books
SET search_vector =
    setweight(to_tsvector('english', coalesce(title, '')), 'A') ||
    setweight(to_tsvector('english', coalesce(author, '')), 'B') ||
    setweight(to_tsvector('english', coalesce(description, '')), 'C');
SQL

echo "Done."
