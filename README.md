# Book Search (Learning Project)

A scaffold for building a book search API with **Java, Maven, Spring Boot, PostgreSQL, and Docker**. This repo is intentionally partially implemented so you can build the core features yourself.

## What you'll build

- A PostgreSQL-backed book catalog with full-text search
- REST APIs for searching books and generating insights (by year, author, etc.)
- A Dockerized local development setup
- Tested, documented endpoints (Postman or VS Code REST Client)

## Project structure

```text
.
├── docker-compose.yml                 # PostgreSQL for local dev
├── scripts/
│   └── load-data.sh                   # Starter data-loading script (adapt to your dataset)
├── src/main/java/com/example/booksearch/
│   ├── BookSearchApplication.java
│   ├── controller/                    # REST endpoints (stubs)
│   ├── service/                       # Business logic (TODOs)
│   ├── repository/                    # Spring Data JPA + search queries (TODOs)
│   ├── model/                         # JPA entity
│   └── dto/                           # API responses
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

2. **Run the API**
   ```bash
   mvn spring-boot:run
   ```

3. **Check the stub endpoint**
   ```bash
   curl http://localhost:8080/api/insights/summary
   ```

> Note: `GET /api/books` and `GET /api/books/search` throw `TODO` errors until you implement them.

## Configuration

Environment variables (see `.env.example`):

- `DB_HOST` (default `localhost`)
- `DB_PORT` (default `5432`)
- `DB_NAME` (default `booksearch`)
- `DB_USER` (default `booksearch`)
- `DB_PASSWORD` (default `booksearch`)
- `PORT` (default `8080`)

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

4. **Refresh the full-text search vector** (the script includes an example). Confirm with:
   ```bash
   docker exec -it book-search-db psql -U booksearch -d booksearch -c "SELECT count(*) FROM books;"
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
- [ ] Implement `GET /api/books/search?q=...` using PostgreSQL full-text search
- [ ] Support filters like `author` and `year` (query params)
- [ ] Add pagination (`page`, `size`) and sorting

### 4) Insights API
- [ ] `GET /api/insights/publication-years` (counts per year)
- [ ] `GET /api/insights/top-authors` (top N authors)
- [ ] `GET /api/insights/summary` (totals, min/max year, etc.)

### 5) Quality & docs
- [ ] Add request validation and error handling
- [ ] Write tests (consider Testcontainers for PostgreSQL)
- [ ] Document endpoints (Postman collection or `.http` files)

## API sketch (to implement)

- `GET /api/books` — list books (add pagination)
- `GET /api/books/search?q=java&year=2017&author=martin` — full-text search + filters
- `GET /api/insights/summary` — dataset summary
- `GET /api/insights/publication-years` — year histogram
- `GET /api/insights/top-authors?limit=10` — top authors

## Tips

- Start with a simple `ILIKE` search, then switch to `tsvector`/`plainto_tsquery` for relevance ranking.
- Use `EXPLAIN ANALYZE` to see how your queries use indexes.
- Keep commits small and document what you learned in this README as you go.

## Troubleshooting

- **Port 5432 in use:** stop local Postgres or change the port mapping in `docker-compose.yml`.
- **Java version mismatch:** set `java.version` in `pom.xml` to your installed JDK.
- **DB connection errors:** confirm the container is healthy with `docker compose ps`.
