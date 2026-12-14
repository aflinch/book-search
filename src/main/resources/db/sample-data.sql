-- Small sample data for local development.
-- Replace with a real import based on the dataset you download.

INSERT INTO books (title, author, publication_year, description) VALUES
('The Pragmatic Programmer', 'Andrew Hunt, David Thomas', 1999, 'Practical advice for software developers.'),
('Clean Code', 'Robert C. Martin', 2008, 'A handbook of agile software craftsmanship.'),
('Designing Data-Intensive Applications', 'Martin Kleppmann', 2017, 'Deep dive into data systems and scalability.');

-- After inserting data, refresh the search_vector if you use it:
-- UPDATE books
-- SET search_vector =
--     setweight(to_tsvector('english', coalesce(title, '')), 'A') ||
--     setweight(to_tsvector('english', coalesce(author, '')), 'B') ||
--     setweight(to_tsvector('english', coalesce(description, '')), 'C');
