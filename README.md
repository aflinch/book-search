# Book Search (Learning Project)

A scaffold for building a book search API with **Java, Maven, Spring Boot, PostgreSQL, and Docker**. This repo is intentionally partially implemented so you can build the core features yourself.

## What you'll build

- A PostgreSQL-backed book catalog with full-text search
- REST APIs for searching books and generating insights (by year, author, etc.)
- A Dockerized local development setup
- Tested, documented endpoints (Postman, Swagger UI, or VS Code REST Client)

## Project structure

```text
.
├── docker-compose.yml                 # PostgreSQL for local dev
├── scripts/
│   └── load-data.sh                   # Starter data-loading script (adapt to your dataset)
├── src/main/java/com/example/booksearch/
│   ├── BookSearchApplication.java     # Spring Boot entry point
│   ├── controller/                    # REST endpoints (Book + Insights + error mapping)
│   ├── service/                       # Business logic / DTO mapping
│   ├── repository/                    # Spring Data JPA queries + native FTS fragment
│   ├── model/                         # JPA entity (Book)
│   └── dto/                           # API response models, sort enums, FieldError
├── src/main/resources/
│   ├── application.yml                # DB config via env vars
│   └── db/
│       ├── schema.sql                 # Starter schema + FTS index
│       └── sample-data.sql            # Optional sample rows
└── pom.xml
```

## Prerequisites

- Java 21+ (or update `java.version` in `pom.xml` to match your JDK)
- Maven 3.9+ (or add the Maven wrapper)
- Docker Desktop

## Quick start

1. **Start PostgreSQL**
   ```bash
   docker compose up -d
   ```

2. **(Optional) Load sample data**
   ```bash
   docker exec -i book-search-db psql -U booksearch -d booksearch < src/main/resources/db/sample-data.sql
   ```
   No manual `search_vector` refresh is needed: it is a `GENERATED ALWAYS AS ... STORED` column (`src/main/resources/db/schema.sql`), so PostgreSQL computes it on every insert/update.

3. **Run the API**
   ```bash
   mvn spring-boot:run
   ```

4. **Try the endpoints**
   ```bash
   curl http://localhost:8080/api/books
   curl "http://localhost:8080/api/books/search?q=clean"
   curl http://localhost:8080/api/insights/summary
   curl http://localhost:8080/api/insights/publication-years
   curl "http://localhost:8080/api/insights/top-authors?limit=5"
   ```

> Note: Search uses PostgreSQL full-text search (`search_vector` + `plainto_tsquery`/`ts_rank`), and insights use real JPQL aggregation queries. `search_vector` is generated automatically by PostgreSQL.

## Configuration

Environment variables (see `.env.example`):

- `DB_HOST` (default `localhost`)
- `DB_PORT` (default `5432`)
- `DB_NAME` (default `booksearch`)
- `DB_USER` (default `booksearch`)
- `DB_PASSWORD` (default `booksearch`)
- `PORT` (default `8080`)

## API docs (Swagger UI)

Springdoc OpenAPI is included in `pom.xml`. When the app is running:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Expand **Book Controller** and use **Try it out** on `/api/books` or `/api/books/search`. The `sort` and `dir` dropdowns show the allowed enum values; invalid values return `400`.

## Data: download & load

The data pipeline uses the **official Project Gutenberg catalog CSV** (`https://www.gutenberg.org/cache/epub/feeds/pg_catalog.csv`, ~20 MB, public domain, no API key). Artifacts live in `data/` (ignored by git so raw/derived CSVs are not committed).

```bash
# 1. Download the raw archive -> data/pg_catalog.csv
./scripts/download-data.sh

# 2. Clean/validate -> data/books.csv (columns: title,author,publication_year,description)
python3 scripts/prepare-gutenberg.py

# 3. Inject into Postgres (search_vector is generated automatically)
./scripts/load-data.sh
```

**How injection works, step by step:**

1. **Download** (`scripts/download-data.sh`) fetches `pg_catalog.csv` with `curl`, skipping the download if the file already exists.
2. **Prepare** (`scripts/prepare-gutenberg.py`) reads the ~80k raw rows with Python's `csv` module and applies validation/cleaning:
   - keeps only `Type=Text` and `Language=en` rows (matching the `'english'` FTS config),
   - requires a non-blank `Title`,
   - normalizes author strings such as `Jefferson, Thomas, 1743-1826` -> `Thomas Jefferson` (and strips trailing life dates),
   - parses `Issued` `YYYY-MM-DD` into `publication_year` (1400..2100; blank otherwise),
   - puts `Subjects` into `description` so the FTS index has searchable body text,
   - writes a header-only CSV `title,author,publication_year,description` and prints row counts.
3. **Inject** (`scripts/load-data.sh`) copies `data/books.csv` into the `book-search-db` container and runs `psql -v ON_ERROR_STOP=1` inside a transaction:
   - `\copy books(title,author,publication_year,description) FROM '/tmp/books.csv' WITH (FORMAT csv, HEADER true)` streams the file into PostgreSQL,
   - no manual `UPDATE` is needed: `search_vector` is a `GENERATED ALWAYS AS ... STORED` column (`schema.sql`) that Postgres computes on every insert/update, weighting title `A`, author `B`, description `C`, so the GIN index stays current automatically,
   - `COMMIT` + a summary `SELECT` verify totals and year bounds.

**Data caveat:** `publication_year` comes from Gutenberg's *edition issue date* (`Issued`), not the work's original publication date, so it starts around 1971. It's a clean, valid integer for year filters and insights; swapping in original publication years is a good next exercise.

Confirm the load and FTS index:
```bash
docker exec -it book-search-db psql -U booksearch -d booksearch -c "SELECT count(*) AS total_books, count(search_vector) AS indexed_books FROM books;"
docker exec -it book-search-db psql -U booksearch -d booksearch -c "SELECT title, author FROM books WHERE search_vector @@ plainto_tsquery('english','pride and prejudice') ORDER BY ts_rank(search_vector, plainto_tsquery('english','pride and prejudice')) DESC LIMIT 5;"
```

**Adapting to another archive:** change the cleaning logic in `scripts/prepare-gutenberg.py` and the column list in `scripts/load-data.sh` to match your CSV; the schema and API stay the same.

### Upgrading an existing database to a generated `search_vector`

`schema.sql` only runs when Docker initializes an empty data volume. For databases created before the generated column, apply `src/main/resources/db/migrations/002-generated-search-vector.sql` once (converts the old column in place, preserving data):

```bash
docker exec -i book-search-db psql -v ON_ERROR_STOP=1 -U booksearch -d booksearch \
  < src/main/resources/db/migrations/002-generated-search-vector.sql
```

Or start fresh: `docker compose down -v && docker compose up -d`, then rerun the three data scripts above.

## Implementation roadmap (suggested)

Work through these in order; each maps to a core learning objective.

### 1) Database & schema
- [x] Finalize `books` table columns for your dataset
- [x] Add/adjust indexes (B-tree for filters, GIN for `search_vector`)
- [x] Maintain `search_vector` via a `GENERATED ALWAYS AS ... STORED` column

### 2) Data ingestion
- [x] Download and clean the Project Gutenberg catalog dataset
- [x] Make `scripts/load-data.sh` work for your format
- [x] Validate row counts and spot-check records

### 3) Search API
- [x] Basic `GET /api/books` and `GET /api/books/search?q=...` (simple LIKE-style match)
- [x] Upgrade search to PostgreSQL full-text search (`tsvector`/`plainto_tsquery`, ranking)
- [x] Support filters like `author` and `year` (query params)
- [x] Add pagination (`page`, `size`) and stable `SearchResponse` DTO
- [x] Add sorting (`sort`/`dir`) and input validation
- [x] Add richer validation/error responses (`ProblemDetail` + `fieldErrors`)

### 4) Insights API
- [x] `GET /api/insights/publication-years` (counts per year)
- [x] `GET /api/insights/top-authors` (top N authors; `limit` clamped to 1..100)
- [x] `GET /api/insights/summary` (totals, min/max year, distinct authors)
- [ ] Add filters / date-range options to insights aggregations

### 5) Quality & docs
- [x] Add starter unit tests (service + controller slice)
- [x] Add request validation/error handling for domain cases
- [x] Add PostgreSQL integration tests (Testcontainers)
- [ ] Document endpoints (Postman collection or `.http` files)

## API sketch

- `GET /api/books?page=0&size=20&sort=id&dir=asc` — paginated book list (implemented)
- `GET /api/books/search?q=java&author=martin&year=2008&sort=relevance&dir=asc&page=0&size=20` — FTS search + filters + sorting + pagination (implemented)
- `GET /api/insights/summary` — dataset summary (implemented)
- `GET /api/insights/publication-years` — year histogram (implemented)
- `GET /api/insights/top-authors?limit=10` — top authors (implemented)

Search response shape (stable custom DTO, not Spring `Page`):
```json
{
  "items": [],
  "page": 0,
  "size": 20,
  "totalItems": 0,
  "totalPages": 0,
  "hasNext": false
}
```

**Sorting (`sort` and `dir`):**
- `sort` accepts `id`, `title`, `author`, `year` on `/api/books`, plus `relevance` on `/api/books/search` (default `relevance` there, `id` on `/api/books`).
- `dir` accepts `asc` or `desc` (default `asc`). It is ignored when `sort=relevance`, which always orders by `ts_rank(...) DESC`.
- Text sorts use `LOWER(...)` with `NULLS LAST`; `id ASC` breaks ties so pagination is stable.
- Native FTS sorting lives in `BookSearchRepositoryCustomImpl` and builds `ORDER BY` only from the `BookSort` enum whitelist.
- Validation rejects unknown `sort`/`dir`, `sort=relevance` on `/api/books`, negative `page`, `size` outside `1..100`, `year` outside `0..2100`, blank `q`, and `q`/`author` longer than 200 characters with `400`.

**Error responses:** all validation, framework, and domain errors use RFC 7807 `ProblemDetail` with a `fieldErrors` array when a request parameter is at fault, e.g. `GET /api/books/search?q=clean&sort=bogus`:
```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Invalid value 'bogus' for parameter 'sort'",
  "instance": "/api/books/search",
  "fieldErrors": [{ "field": "sort", "message": "Invalid value" }]
}
```

Insights response shapes (`minPublicationYear`/`maxPublicationYear` are `null` for an empty table):

`GET /api/insights/summary`
```json
{ "totalBooks": 3, "minPublicationYear": 1997, "maxPublicationYear": 2008, "distinctAuthors": 2 }
```

`GET /api/insights/publication-years`
```json
[{ "year": 1997, "bookCount": 1 }, { "year": 2008, "bookCount": 2 }]
```

`GET /api/insights/top-authors?limit=10`
```json
[{ "author": "Robert C. Martin", "bookCount": 2 }]
```

The insights aggregations are JPQL `GROUP BY`/`COUNT` queries in `BookRepository`; `InsightsService` clamps the `limit` for top authors and `InsightsController` exposes typed DTOs so Swagger UI documents the schemas.

## Testing

Run all tests (requires Docker for Testcontainers):

```bash
mvn test
```

Included tests:
- `src/test/java/com/example/booksearch/dto/BookSortTest.java` (enum whitelist: JPA properties + SQL ORDER BY fragments)
- `src/test/java/com/example/booksearch/repository/BookSearchRepositoryCustomImplTest.java` (native FTS SQL, parameter casts, pagination, and `PageImpl` assembly)
- `src/test/java/com/example/booksearch/service/BookServiceTest.java` (search guard/normalization, sort delegation, and DTO mapping)
- `src/test/java/com/example/booksearch/controller/BookControllerTest.java` (MockMvc API shape, sort/dir params, and ProblemDetail validation errors)
- `src/test/java/com/example/booksearch/controller/ApiExceptionHandlerTest.java` (ProblemDetail mapping, fieldErrors, and 500 fallback)
- `src/test/java/com/example/booksearch/service/InsightsServiceTest.java` (insights delegation + limit clamping)
- `src/test/java/com/example/booksearch/controller/InsightsControllerTest.java` (MockMvc insights response shapes)
- `src/test/java/com/example/booksearch/BookRepositoryIntegrationTest.java` (real PostgreSQL FTS, generated `search_vector`, sorting, pagination, and aggregations via Testcontainers)

Testcontainers uses Docker API `1.44` (set in `pom.xml` surefire `argLine`) for compatibility with Docker Engine 29+.

## Tips

- Start with a simple `ILIKE` search, then switch to `tsvector`/`plainto_tsquery` for relevance ranking.
- Use `EXPLAIN ANALYZE` to see how your queries use indexes.
- Keep commits small and document what you learned in this README as you go.

## Troubleshooting

- **Port 5432 in use:** stop local Postgres or change the port mapping in `docker-compose.yml`.
- **Java version mismatch:** set `java.version` in `pom.xml` to your installed JDK.
- **DB connection errors:** confirm the container is healthy with `docker compose ps`.
