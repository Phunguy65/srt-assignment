-- Seed a test account with 100 todos to exercise server-side pagination.
--
-- Test account credentials:
--   email:    tester@example.com
--   username: tester
--   password: Password123!
--
-- With the default page size of 10, 100 todos yield exactly 10 pages.
-- Statuses, priorities, and due dates are interleaved so status/priority
-- filtering can be exercised alongside pagination.
--
-- Usage (Docker Compose Postgres):
--   docker compose exec -T postgres psql -U todo -d todo < scripts/seed-test-account.sql
--
-- Usage (local Postgres):
--   psql "postgresql://todo:todo@localhost:5432/todo" -f scripts/seed-test-account.sql
--
-- The script is idempotent: the user is upserted and its todos are replaced.

BEGIN;

INSERT INTO users (id, email, username, display_name, password_hash)
VALUES (
  '11111111-1111-1111-1111-111111111111',
  'tester@example.com',
  'tester',
  'Pagination Tester',
  '$2b$10$fmnuKqtogSWhYoHMd6RhLeWEWQGT2g2V3ZOu5Q6IFhPKmpWhbbZzu'
)
ON CONFLICT (email) DO UPDATE
  SET username = EXCLUDED.username,
      display_name = EXCLUDED.display_name,
      password_hash = EXCLUDED.password_hash;

DELETE FROM todos
WHERE owner_id = '11111111-1111-1111-1111-111111111111';

INSERT INTO todos (
  id, owner_id, title, description, status, priority, due_date, created_at, updated_at
)
SELECT
  gen_random_uuid(),
  '11111111-1111-1111-1111-111111111111',
  'Task ' || lpad(n::text, 3, '0'),
  'Seeded task number ' || n || ' for pagination testing',
  CASE WHEN n % 3 = 0 THEN 'DONE' ELSE 'TODO' END,
  CASE n % 3 WHEN 0 THEN 'HIGH' WHEN 1 THEN 'MEDIUM' ELSE 'LOW' END,
  (CURRENT_DATE + (n % 30))::date,
  now() - (make_interval(mins => 100 - n)),
  now() - (make_interval(mins => 100 - n))
FROM generate_series(1, 100) AS n;

COMMIT;

SELECT count(*) AS seeded_todos
FROM todos
WHERE owner_id = '11111111-1111-1111-1111-111111111111';
