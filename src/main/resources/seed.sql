-- Development seed for MySQL. Run schema.sql first, then this file once.
-- All seven tables must be empty. Explicit IDs make relationships easy to inspect.
-- Run the whole script in one connection; ROLLBACK if any statement fails.
-- Login: alice@example.com / seed1234! (same password for all seed members).
-- Password hashes use BCrypt with cost 10, matching SecurityConfig.
-- application.yaml disables automatic SQL initialization; execute manually.

START TRANSACTION;

INSERT INTO member (id, address, password_hash, username, url, bio, created_at, modified_at)
VALUES
    (1, 'alice@example.com', '$2a$10$x.DcMvT3Ucg1buIYxiatLeFF2kaTDmc6RLqG.DqaWvJcaBb/4xoZa', 'alice', NULL, 'Java and Spring developer.', '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
    (2, 'bob@example.com', '$2a$10$x.DcMvT3Ucg1buIYxiatLeFF2kaTDmc6RLqG.DqaWvJcaBb/4xoZa', 'bob', NULL, 'Interested in databases and query tuning.', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
    (3, 'carol@example.com', '$2a$10$x.DcMvT3Ucg1buIYxiatLeFF2kaTDmc6RLqG.DqaWvJcaBb/4xoZa', 'carol', NULL, 'Learning web development through small projects.', '2026-12-02 09:00:00', '2026-12-02 09:00:00'),
    (4, 'dave@example.com', '$2a$10$x.DcMvT3Ucg1buIYxiatLeFF2kaTDmc6RLqG.DqaWvJcaBb/4xoZa', 'dave', NULL, NULL, '2026-12-03 09:00:00', '2026-12-03 09:00:00');

INSERT INTO tag (id, name, created_at, modified_at)
VALUES
    (1, 'java', '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
    (2, 'spring', '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
    (3, 'jpa', '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
    (4, 'mysql', '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
    (5, 'testing', '2026-12-01 09:00:00', '2026-12-01 09:00:00');

INSERT INTO article (id, slug, title, description, body, author_id, created_at, modified_at)
VALUES
    (1, 'getting-started-with-spring', 'Getting started with Spring', 'Build a simple REST API with Spring.', 'Start with a controller, move business logic into a service, and persist data through a repository.', 1, '2026-12-04 09:00:00', '2026-12-04 09:00:00'),
    (2, 'understanding-jpa-relationships', 'Understanding JPA relationships', 'Map authors, articles, and comments.', 'An article belongs to one author and can have many comments. Define the owning side and use foreign keys to preserve integrity.', 1, '2026-12-05 09:00:00', '2026-12-06 10:00:00'),
    (3, 'mysql-index-basics', 'MySQL index basics', 'Use indexes to improve common queries.', 'Choose indexes based on actual filters and ordering. Check the execution plan before and after adding an index.', 2, '2026-12-06 09:00:00', '2026-12-06 09:00:00'),
    (4, 'testing-a-rest-api', 'Testing a REST API', 'Cover successful requests and validation failures.', 'Create isolated fixtures for each test. Verify status codes and response bodies, including authentication and invalid input cases.', 3, '2026-12-07 09:00:00', '2026-12-07 09:00:00'),
    (5, 'avoiding-the-n-plus-one-problem', 'Avoiding the N plus one problem', 'Load related data without excessive queries.', 'Inspect generated SQL when loading article lists. Use a projection or a suitable fetch strategy for the response data you need.', 2, '2026-12-08 09:00:00', '2026-12-09 10:00:00'),
    (6, 'my-first-development-note', 'My first development note', 'A small note without tags or reactions.', 'Today I created my first article. Next I will explore comments, favorites, and the personal feed.', 3, '2026-12-10 09:00:00', '2026-12-10 09:00:00');

INSERT INTO comment (id, body, article_id, author_id, created_at, modified_at)
VALUES
    (1, 'This helped me structure my first API.', 1, 3, '2026-12-04 12:00:00', '2026-12-04 12:00:00'),
    (2, 'A repository keeps persistence concerns in one place.', 1, 2, '2026-12-04 13:00:00', '2026-12-04 13:00:00'),
    (3, 'Could you explain lazy loading as well?', 2, 3, '2026-12-06 12:00:00', '2026-12-06 12:00:00'),
    (4, 'I will cover lazy loading in a follow-up article.', 2, 1, '2026-12-06 13:00:00', '2026-12-06 13:00:00'),
    (5, 'Checking the execution plan made a big difference.', 3, 1, '2026-12-07 12:00:00', '2026-12-07 12:00:00'),
    (6, 'The validation failure cases are useful.', 4, 2, '2026-12-08 12:00:00', '2026-12-08 12:00:00'),
    (7, 'Projections worked well for my article list.', 5, 1, '2026-12-09 12:00:00', '2026-12-09 12:00:00');

-- Dave intentionally has no follows, articles, comments, or favorites.
INSERT INTO follow (id, follower_id, followee_id, created_at, modified_at)
VALUES
    (1, 1, 2, '2026-12-03 10:00:00', '2026-12-03 10:00:00'),
    (2, 1, 3, '2026-12-03 11:00:00', '2026-12-03 11:00:00'),
    (3, 2, 1, '2026-12-03 12:00:00', '2026-12-03 12:00:00'),
    (4, 3, 1, '2026-12-03 13:00:00', '2026-12-03 13:00:00');

INSERT INTO article_tag (article_id, tag_id)
VALUES
    (1, 1), (1, 2),
    (2, 1), (2, 2), (2, 3),
    (3, 4),
    (4, 2), (4, 5),
    (5, 3), (5, 4);

INSERT INTO article_favorite (article_id, member_id)
VALUES
    (1, 2), (1, 3),
    (2, 2), (2, 3),
    (3, 1),
    (4, 1), (4, 2),
    (5, 1);

COMMIT;
