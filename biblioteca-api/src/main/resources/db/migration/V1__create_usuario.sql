create table usuario (
    id uuid primary key,
    keycloak_sub varchar(255) not null,
    email varchar(255) not null,
    nome varchar(255) not null,
    criado_em timestamptz not null default now()
);

create unique index uq_usuario_keycloak_sub on usuario (keycloak_sub);
create unique index uq_usuario_email on usuario (email);
