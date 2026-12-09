create table biblioteca (
    id uuid primary key,
    dono_id uuid not null,
    nome varchar(120) not null,
    descricao text,
    prazo_dias integer not null default 14,
    criado_em timestamptz not null default now(),
    atualizado_em timestamptz not null default now(),
    constraint fk_biblioteca_dono foreign key (dono_id) references usuario (id),
    constraint uq_biblioteca_dono unique (dono_id),
    constraint ck_biblioteca_prazo check (prazo_dias between 1 and 90)
);

create table livro (
    id uuid primary key,
    biblioteca_id uuid not null,
    titulo varchar(200) not null,
    autor varchar(150) not null,
    paginas integer,
    isbn varchar(20),
    editora varchar(120),
    ano integer,
    genero varchar(80),
    sinopse text,
    localizacao varchar(120),
    estado_conservacao varchar(20),
    capa_base64 text,
    capa_mime varchar(50),
    disponivel boolean not null default true,
    criado_em timestamptz not null default now(),
    atualizado_em timestamptz not null default now(),
    constraint fk_livro_biblioteca foreign key (biblioteca_id) references biblioteca (id),
    constraint ck_livro_paginas check (paginas is null or paginas > 0),
    constraint ck_livro_ano check (ano is null or (ano between 1 and 2100)),
    constraint ck_livro_conservacao check (estado_conservacao in ('NOVO', 'BOM', 'REGULAR', 'DANIFICADO')),
    constraint ck_livro_capa check (
        (capa_base64 is null and capa_mime is null)
        or (capa_base64 is not null and capa_mime is not null)
    )
);

create index ix_livro_biblioteca on livro (biblioteca_id);

create table emprestimo (
    id uuid primary key,
    livro_id uuid not null,
    leitor_id uuid not null,
    status varchar(20) not null,
    solicitado_em timestamptz not null default now(),
    aprovado_em timestamptz,
    prazo_em date,
    devolvido_em timestamptz,
    renovacoes integer not null default 0,
    constraint fk_emprestimo_livro foreign key (livro_id) references livro (id),
    constraint fk_emprestimo_leitor foreign key (leitor_id) references usuario (id),
    constraint ck_emprestimo_status check (status in ('SOLICITADO', 'ATIVO', 'DEVOLVIDO', 'RECUSADO', 'CANCELADO')),
    constraint ck_emprestimo_renovacoes check (renovacoes between 0 and 1)
);

create index ix_emprestimo_livro on emprestimo (livro_id);
create index ix_emprestimo_leitor on emprestimo (leitor_id);
create unique index uq_emprestimo_ativo_por_livro on emprestimo (livro_id) where status = 'ATIVO';
