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
│   ├── controller/                    # REST endpoints (Book + Insights)
│   ├── service/                       # Business logic / DTO mapping
│   ├── repository/                    # Spring Data JPA queries
│   ├── model/                         # JPA entity (Book)
│   └── dto/                           # API response models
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
   If you load sample data this way, refresh `search_vector` (the loader script does this automatically):
   ```bash
   docker exec -i book-search-db psql -U booksearch -d booksearch -c "UPDATE books SET search_vector = setweight(to_tsvector('english', coalesce(title, '')), 'A') || setweight(to_tsvector('english', coalesce(author, '')), 'B') || setweight(to_tsvector('english', coalesce(description, '')), 'C');"
   ```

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

> Note: Search uses PostgreSQL full-text search (`search_vector` + `plainto_tsquery`/`ts_rank`), and insights use real JPQL aggregation queries. If you load data manually, refresh `search_vector` (see schema/script).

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

## Data: download & load (learning exercise)

1. **Choose a public dataset** (examples):
   - Project Gutenberg metadata
   - Open Library dumps
   - A curated books CSV from a public archive

2. **Inspect the fields** you get (title, author, year, subjects, description, etc.) and adapt:
   - `src/main/resources/db/schema.sql`
   - `src/main/java/com/example/booksearch/model/Book.java`
   - `scripts/load-data.sh` (column list in `\copy`)

3. **Load the data** into the running container:
   ```bash
   ./scripts/load-data.sh data/books.csv
   ```

4. **Refresh the full-text search vector** (the load script does this automatically; run manually for ad-hoc SQL loads). Confirm with:
   ```bash
   docker exec -it book-search-db psql -U booksearch -d booksearch -c "SELECT count(*) FROM books;"
   docker exec -it book-search-db psql -U booksearch -d booksearch -c "SELECT count(*) FROM books WHERE search_vector IS NULL;"
   ```

## Implementation roadmap (suggested)

Work through these in order; each maps to a core learning objective.

### 1) Database & schema
- [ ] Finalize `books` table columns for your dataset
- [ ] Add/adjust indexes (B-tree for filters, GIN for `search_vector`)
- [ ] Decide how `search_vector` is maintained (manual refresh, trigger, or generated column)

### 2) Data ingestion
- [ ] Download and clean the dataset
- [ ] Make `scripts/load-data.sh` work for your format
- [ ] Validate row counts and spot-check records

### 3) Search API
- [x] Basic `GET /api/books` and `GET /api/books/search?q=...` (simple LIKE-style match)
- [x] Upgrade search to PostgreSQL full-text search (`tsvector`/`plainto_tsquery`, ranking)
- [x] Support filters like `author` and `year` (query params)
- [x] Add pagination (`page`, `size`) and stable `SearchResponse` DTO
- [ ] Add sorting and richer validation/error responses

### 4) Insights API
- [x] `GET /api/insights/publication-years` (counts per year)
- [x] `GET /api/insights/top-authors` (top N authors; `limit` clamped to 1..100)
- [x] `GET /api/insights/summary` (totals, min/max year, distinct authors)
- [ ] Add filters / date-range options to insights aggregations

### 5) Quality & docs
- [x] Add starter unit tests (service + controller slice)
- [ ] Add request validation/error handling for domain cases
- [ ] Add PostgreSQL integration tests (Testcontainers)
- [ ] Document endpoints (Postman collection or `.http` files)

## API sketch

- `GET /api/books?page=0&size=20` — paginated book list (implemented)
- `GET /api/books/search?q=java&author=martin&year=2008&page=0&size=20` — FTS search + filters + pagination (implemented)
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

Unit tests (no Docker/PostgreSQL required):

```bash
mvn test
```

Included starter tests:
- `src/test/java/com/example/booksearch/service/BookServiceTest.java` (search guard/normalization + DTO mapping)
- `src/test/java/com/example/booksearch/controller/BookControllerTest.java` (MockMvc API shape + paging validation)
- `src/test/java/com/example/booksearch/service/InsightsServiceTest.java` (insights delegation + limit clamping)
- `src/test/java/com/example/booksearch/controller/InsightsControllerTest.java` (MockMvc insights response shapes)

## Tips

- Start with a simple `ILIKE` search, then switch to `tsvector`/`plainto_tsquery` for relevance ranking.
- Use `EXPLAIN ANALYZE` to see how your queries use indexes.
- Keep commits small and document what you learned in this README as you go.

## Troubleshooting

- **Port 5432 in use:** stop local Postgres or change the port mapping in `docker-compose.yml`.
- **Java version mismatch:** set `java.version` in `pom.xml` to your installed JDK.
- **DB connection errors:** confirm the container is healthy with `docker compose ps`.
