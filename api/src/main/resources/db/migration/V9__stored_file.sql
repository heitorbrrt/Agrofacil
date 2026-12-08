-- V9__stored_file.sql: armazenamento opcional de anexos e documentos no PostgreSQL.
-- Usado quando STORAGE_TYPE=database (ex.: hospedagens gratuitas com disco efêmero como Render Free).
create table stored_file (
  storage_key text primary key,
  content     bytea not null,
  updated_at  timestamptz not null default now()
);
