-- Migration 003: add/normalize password_hash and harden auth data

ALTER TABLE users
ADD COLUMN IF NOT EXISTS password_hash VARCHAR(255);

-- Ensure existing rows have a non-null password hash placeholder before conversion.
UPDATE users
SET password_hash = 'ChangeMe123!'
WHERE password_hash IS NULL OR TRIM(password_hash) = '';

-- Convert any non-bcrypt value to bcrypt using PostgreSQL pgcrypto.
CREATE EXTENSION IF NOT EXISTS pgcrypto;

UPDATE users
SET password_hash = crypt(password_hash, gen_salt('bf'))
WHERE password_hash NOT LIKE '$2a$%'
  AND password_hash NOT LIKE '$2b$%'
  AND password_hash NOT LIKE '$2y$%';

ALTER TABLE users
ALTER COLUMN password_hash SET NOT NULL;
