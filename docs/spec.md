# Spec — Biblioteca Particular

> Status: rascunho para implementação · Última atualização: 2026-12-09
> Vocabulário: [`GLOSSARY.md`](../GLOSSARY.md) · Decisões: [`docs/adr/`](./adr/)

## 1. Contexto

Pessoas que mantêm acervos físicos emprestam livros para amigos, alunos e conhecidos, mas
controlam tudo em planilhas ou cadernos: não sabem quem está com qual livro, desde quando,
nem quando vence o prazo.

A plataforma resolve isso permitindo que qualquer **Usuário** crie **uma** biblioteca,
cadastre seu **Acervo** e controle **Empréstimos**. O acervo é público para consulta; a
retirada depende da aprovação do **Dono**.

## 2. Objetivo do MVP

Aplicação web responsivo em que:

1. Qualquer pessoa consulta o catálogo de todas as bibliotecas, mesmo sem login.
2. Um usuário autenticado cria e administra a própria biblioteca.
3. Um usuário autenticado solicita um livro e o dono aprova ou recusa.
4. O dono acompanha prazos, renovações, devoluções e atrasos.

## 3. Fora de escopo

- Livros digitais (apenas acervo físico).
- Mais de uma cópia do mesmo título — cada **Livro** é a cópia física.
- Reservas/filas de espera.
- Multas e cobranças.
- Colaboradores ou administradores convidados.
- Aplicativo nativo (apenas web responsivo).
- Notificações push; e-mail só na Fase 2.
- Pagamentos, chat e avaliações.

## 4. Decisões registradas

| ADR | Decisão |
| --- | --- |
| [0001](./adr/0001-conta-unica.md) | Conta única; Dono e Leitor são relações, não papéis. |
| [0002](./adr/0002-uma-biblioteca-por-usuario.md) | Uma biblioteca por usuário, sem colaboradores. |
| [0003](./adr/0003-livro-e-a-copia-fisica.md) | Livro é a cópia física; sem entidade Exemplar. |
| [0004](./adr/0004-emprestimo-por-solicitacao.md) | Empréstimo por solicitação e aprovação, sem cadastro de leitores. |
| [0005](./adr/0005-catalogo-publico.md) | Catálogo público; empréstimo privado. |
| [0006](./adr/0006-sem-reservas.md) | Sem reservas; disponibilidade binária. |
| [0007](./adr/0007-stack.md) | Vue, Spring Boot, Keycloak e PostgreSQL em Docker Compose (monorepo). |
| [0008](./adr/0008-capa-base64.md) | Capa em base64 no PostgreSQL, até 2 MB. |

## 5. Atores e autorização

Existe um único tipo de conta: **Usuário**. Não há papéis no Keycloak.

| Relação | Pode |
| --- | --- |
| Visitante (sem login) | Navegar e buscar bibliotecas e livros. |
| **Leitor** (autenticado) | Solicitar empréstimo em bibliotecas de outros, cancelar solicitação pendente, renovar, registrar devolução. |
| **Dono** | Criar/editar a própria biblioteca, cadastrar/editar/desmarcar livros, aprovar/recusar solicitações. Não pode solicitar empréstimo da própria biblioteca. |

A autorização é derivada do vínculo `biblioteca.dono_id = usuario.id`, nunca de um papel
armazenado no token.

## 6. Modelo de domínio

```
Usuario 1 ──── 0..1 Biblioteca 1 ──── * Livro 1 ──── * Emprestimo * ──── 1 Usuario
```

- Um **Usuario** cria no máximo uma **Biblioteca**.
- Uma **Biblioteca** tem vários **Livros**.
- Um **Livro** tem vários **Empréstimos** ao longo do tempo, mas no máximo um ativo.
- O **Leitor** de um **Empréstimo** é outro (ou o mesmo) **Usuario**.

### 6.1 Usuario

| Campo | Tipo | Regra |
| --- | --- | --- |
| `id` | UUID | PK |
| `keycloak_sub` | varchar | único, origem no Keycloak |
| `email` | varchar | único |
| `nome` | varchar | vem do token; editável |
| `criado_em` | timestamptz | default now |

### 6.2 Biblioteca

| Campo | Tipo | Regra |
| --- | --- | --- |
| `id` | UUID | PK |
| `dono_id` | UUID | FK `usuario`, **unique** |
| `nome` | varchar(120) | obrigatório |
| `descricao` | text | opcional |
| `prazo_dias` | int | default 14, mínimo 1, máximo 90 |
| `criado_em` / `atualizado_em` | timestamptz | |

### 6.3 Livro

| Campo | Tipo | Regra |
| --- | --- | --- |
| `id` | UUID | PK |
| `biblioteca_id` | UUID | FK `biblioteca`, indexado |
| `titulo` | varchar(200) | **obrigatório** |
| `autor` | varchar(150) | **obrigatório** |
| `paginas` | int | opcional, > 0 |
| `isbn` | varchar(20) | opcional |
| `editora` | varchar(120) | opcional |
| `ano` | int | opcional, 1..2100 |
| `genero` | varchar(80) | opcional |
| `sinopse` | text | opcional |
| `localizacao` | varchar(120) | opcional (estante/prateleira) |
| `estado_conservacao` | enum | opcional: `NOVO`, `BOM`, `REGULAR`, `DANIFICADO` |
| `capa_base64` | text | opcional, data URI sem prefixo |
| `capa_mime` | varchar(50) | `image/jpeg`, `image/png` ou `image/webp` |
| `disponivel` | boolean | default `true`; liga/desliga manual do Dono |
| `criado_em` / `atualizado_em` | timestamptz | |

`capa_base64` + `capa_mime` limitados a 2 MB decodificados (validar no back e redimensionar no front).

### 6.4 Emprestimo

| Campo | Tipo | Regra |
| --- | --- | --- |
| `id` | UUID | PK |
| `livro_id` | UUID | FK `livro` |
| `leitor_id` | UUID | FK `usuario` |
| `status` | enum | `SOLICITADO`, `ATIVO`, `DEVOLVIDO`, `RECUSADO`, `CANCELADO` |
| `solicitado_em` | timestamptz | default now |
| `aprovado_em` | timestamptz | preenchido na aprovação |
| `prazo_em` | date | `aprovado_em + prazo_dias` |
| `devolvido_em` | timestamptz | preenchido na devolução |
| `renovacoes` | int | default 0, máximo 1 na Fase 1 |

Índice parcial que garante **um único empréstimo ativo por livro**:

```sql
CREATE UNIQUE INDEX uq_emprestimo_ativo_por_livro
  ON emprestimo (livro_id) WHERE status = 'ATIVO';
```

## 7. Regras de negócio

- **RN1** — Cada usuário pode criar no máximo uma biblioteca (garantido por `unique(dono_id)`).
- **RN2** — O catálogo (bibliotecas e livros) é público; dados de empréstimos não são.
- **RN3** — Só o dono edita a própria biblioteca e os próprios livros.
- **RN4** — Toda retirada nasce como `SOLICITADO`; o dono aprova (`ATIVO`) ou recusa (`RECUSADO`).
- **RN5** — O dono **não pode** solicitar empréstimo da própria biblioteca; para tirar um livro de circulação, ele usa a disponibilidade (RN14).
- **RN6** — Só é possível solicitar/aprovar um livro **disponível**: `disponivel = true` e sem empréstimo `ATIVO`.
- **RN7** — No máximo um empréstimo `ATIVO` por livro, garantido no banco.
- **RN8** — Ao aprovar uma solicitação, as demais solicitações pendentes do mesmo livro são recusadas automaticamente.
- **RN9** — O prazo é `aprovado_em + prazo_dias` da biblioteca.
- **RN10** — O leitor pode renovar **uma vez**, apenas enquanto `ATIVO` e antes do vencimento; a renovação soma `prazo_dias` ao prazo.
- **RN11** — Atraso é **calculado** (`ATIVO` e hoje > `prazo_em`); não muda o status nem bloqueia o leitor.
- **RN12** — A devolução (`DEVOLVIDO`) libera o livro para novas solicitações.
- **RN13** — Não há reservas nem multas.
- **RN14** — O dono pode marcar um livro como indisponível a qualquer momento, exceto com empréstimo `ATIVO`.
- **RN15** — Livro só pode ser excluído se nunca teve empréstimo; caso contrário, use a indisponibilidade.
- **RN16** — O leitor pode cancelar a própria solicitação enquanto ela estiver `SOLICITADO`.

### Transições de estado

```
            aprovar               devolver
SOLICITADO ────────▶ ATIVO ────────────────▶ DEVOLVIDO
    │                  │
    │ recusar          │ renovar (1x, antes do prazo)
    ▼                  └──▶ ATIVO (prazo estendido)
 RECUSADO

SOLICITADO ──cancelar──▶ CANCELADO
```

## 8. Fluxos principais

### 8.1 Login e sincronização do usuário

1. O front redireciona ao Keycloak (Authorization Code + PKCE).
2. Após o login, o front envia o access token (Bearer) à API.
3. A API valida assinatura, `iss`, `aud` e `exp`.
4. No primeiro acesso, a API cria/atualiza `usuario` a partir de `sub`, `email` e `name`.

### 8.2 Criar biblioteca

1. Usuário autenticado sem biblioteca acessa “Minha biblioteca”.
2. Informa nome e, opcionalmente, descrição e prazo.
3. A API rejeita com `409` se o usuário já tiver biblioteca.

### 8.3 Cadastrar livro

1. Dono abre “Meus livros” → “Novo livro”.
2. Informa título e autor (obrigatórios) e demais campos.
3. Envia capa (opcional); o front redimensiona e converte para base64 antes do envio.
4. A API valida tamanho/MIME e grava.

### 8.4 Solicitar e aprovar empréstimo

1. Visitante ou usuário consulta o catálogo público e abre um livro disponível.
2. Usuário autenticado (que não seja o dono) clica em “Solicitar empréstimo”.
3. A API cria um `Emprestimo` com status `SOLICITADO`.
4. O dono vê a solicitação em “Solicitações” e aprova ou recusa.
5. Na aprovação, o livro fica indisponível e as demais solicitações pendentes são recusadas.
6. O dono não pode solicitar empréstimo da própria biblioteca; se o livro não deve circular, ele o marca como indisponível.

### 8.5 Renovar e devolver

1. O leitor vê “Meus empréstimos” com prazo e situação.
2. Pode renovar uma vez antes do vencimento.
3. Dono ou leitor registram a devolução; o livro volta a ficar disponível.

## 9. Telas (Vue)

| Rota | Acesso | Conteúdo |
| --- | --- | --- |
| `/` | público | Catálogo: busca por título/autor/ISBN, filtros por biblioteca, gênero e disponibilidade |
| `/livros/:id` | público | Detalhe do livro, biblioteca, estado e botão “Solicitar empréstimo” |
| `/bibliotecas/:id` | público | Acervo de uma biblioteca |
| `/minha-biblioteca` | dono | Visão geral: total de livros, ativos, atrasados, solicitações pendentes |
| `/minha-biblioteca/livros` | dono | Lista, criar/editar e alternar disponibilidade |
| `/minha-biblioteca/solicitacoes` | dono | Aprovar/recusar solicitações |
| `/minha-biblioteca/emprestimos` | dono | Empréstimos ativos, atrasados e histórico |
| `/meus-emprestimos` | leitor | Solicitações e empréstimos do usuário, renovar/devolver |
| `/perfil` | autenticado | Nome e e-mail |

O login e o cadastro são telas hospedadas pelo Keycloak.

## 10. API (Spring Boot)

Base: `/api`. Autenticação: `Authorization: Bearer <token>`; rotas públicas não exigem token.

### Público

| Método | Rota | Descrição |
| --- | --- | --- |
| GET | `/bibliotecas?q=` | Lista bibliotecas |
| GET | `/bibliotecas/{id}` | Detalhe da biblioteca |
| GET | `/bibliotecas/{id}/livros?q=&genero=&disponivel=` | Acervo |
| GET | `/livros?q=&bibliotecaId=&genero=&disponivel=` | Busca global |
| GET | `/livros/{id}` | Detalhe do livro |

### Autenticado

| Método | Rota | Descrição |
| --- | --- | --- |
| GET | `/me` | Usuário atual (sincroniza no primeiro acesso) |
| PATCH | `/me` | Atualiza nome |
| POST | `/bibliotecas` | Cria a biblioteca do usuário (`409` se já existir) |
| PUT | `/bibliotecas/{id}` | Edita (somente dono) |
| POST | `/bibliotecas/{id}/livros` | Cadastra livro (somente dono) |
| PUT | `/livros/{id}` | Edita livro (somente dono) |
| PATCH | `/livros/{id}/disponibilidade` | Liga/desliga disponibilidade (somente dono) |
| DELETE | `/livros/{id}` | Exclui se nunca houve empréstimo (somente dono) |
| POST | `/livros/{id}/emprestimos` | Solicita empréstimo |
| GET | `/emprestimos/me` | Meus empréstimos e solicitações |
| POST | `/emprestimos/{id}/cancelamento` | Cancela solicitação própria |
| POST | `/emprestimos/{id}/aprovacao` | Aprova (somente dono) |
| POST | `/emprestimos/{id}/recusa` | Recusa (somente dono) |
| POST | `/emprestimos/{id}/renovacao` | Renova (somente leitor, 1x) |
| POST | `/emprestimos/{id}/devolucao` | Registra devolução (dono ou leitor) |
| GET | `/bibliotecas/minha/solicitacoes` | Solicitações pendentes (dono) |
| GET | `/bibliotecas/minha/emprestimos` | Empréstimos da biblioteca (dono) |

Erros seguem o formato `ProblemDetail` (RFC 9457), com `400`, `401`, `403`, `404`, `409` e `422`.

## 11. Infraestrutura

Monorepo:

```
teste-ia/
├── biblioteca-api/        # Spring Boot
├── biblioteca-front/      # Vue
├── docker/
│   ├── keycloak/realm-biblioteca.json
│   └── postgres/init/01-keycloak-db.sql
├── docs/
│   ├── adr/
│   ├── desenvolvimento.md
│   └── spec.md
├── GLOSSARY.md
├── docker-compose.yml
└── skills-lock.json
```

`docker-compose.yml` sobe a infraestrutura de desenvolvimento:

- `postgres` — banco `biblioteca` e banco `keycloak`
- `keycloak` — realm `biblioteca` importado, client público `biblioteca-front` (PKCE) e audience `biblioteca-api`

Em desenvolvimento, a API e o front rodam fora do Compose (`./mvnw spring-boot:run` e
`npm run dev`); a containerização das duas aplicações fica para depois. Instruções em
[`docs/desenvolvimento.md`](./desenvolvimento.md).

Variáveis principais da API: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `KEYCLOAK_ISSUER`,
`API_AUDIENCE`, `CORS_ALLOWED_ORIGINS`. Do front: `VITE_KEYCLOAK_URL`,
`VITE_KEYCLOAK_REALM`, `VITE_KEYCLOAK_CLIENT_ID`, `VITE_API_URL`.

## 12. Fases

### Fase 1 — MVP

- Login via Keycloak e sincronização de usuário.
- Criar/editar biblioteca (uma por usuário) com prazo configurável.
- CRUD de livros com capa, conservação e disponibilidade.
- Catálogo público com busca e filtros.
- Solicitação, aprovação, recusa, cancelamento, renovação e devolução.
- Painéis do dono e do leitor.

### Fase 2

- Perfil e histórico detalhado do leitor.
- Relatórios: acervo, empréstimos ativos, atrasados e mais emprestados.
- Notificações por e-mail (solicitação, aprovação, vencimento próximo, atraso).
- Login com Google e magic link.
- Busca global de bibliotecas/usuários.

### Fase 3

- Aquisições, doações e baixas de livros, com histórico.
- Exportação do acervo (CSV).

## 13. Critérios de aceite (MVP)

1. Visitante navega pelo catálogo e busca por título, autor ou ISBN sem login.
2. Usuário autenticado cria uma biblioteca; a segunda tentativa retorna `409`.
3. Dono cadastra livro só com título e autor; capa acima de 2 MB é rejeitada.
4. Dono edita e desmarca livro; desmarcar com empréstimo ativo retorna `422`.
5. Leitor solicita livro disponível; dono aprova; livro fica indisponível.
6. Nova solicitação para livro com empréstimo ativo é rejeitada.
7. Aprovar uma solicitação recusa automaticamente as demais do mesmo livro.
8. Dono tentando solicitar empréstimo da própria biblioteca é rejeitado (`403`).
9. Leitor renova uma vez antes do vencimento; a segunda tentativa retorna `422`.
10. Empréstimo vencido aparece como atrasado sem alterar o status.
11. Devolução libera o livro para novas solicitações.
12. As regras de isolamento impedem que um usuário edite biblioteca ou livro de outro.

## 14. Regras de borda adotadas (confirmar)

Estas decisões fecharam o spec por padrão; ajuste se discordar:

- **Várias solicitações pendentes** para o mesmo livro são permitidas; aprovar uma recusa as demais.
- **Renovação** só é aceita antes do vencimento; depois, apenas devolução.
- **Catálogo anônimo**: navegar não exige login; solicitar exige.
- **Exclusão** de livro só sem histórico; exclusão de biblioteca fica fora do MVP.
- **Capa** é opcional; o front redimensiona e envia base64 (máx. 2 MB).
