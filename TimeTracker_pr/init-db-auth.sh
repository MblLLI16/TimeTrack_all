#!/bin/bash
set -e

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-EOSQL
    CREATE ROLE root WITH LOGIN PASSWORD '123';
    ALTER ROLE root CREATEDB;
    CREATE DATABASE "Time-tracker-auth" OWNER root;
EOSQL
