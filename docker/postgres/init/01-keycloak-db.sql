-- Executado apenas na primeira inicialização do volume do PostgreSQL.
-- O banco "biblioteca" e o usuário "biblioteca" já são criados pelo entrypoint.
CREATE USER keycloak WITH PASSWORD 'keycloak';
CREATE DATABASE keycloak OWNER keycloak;
