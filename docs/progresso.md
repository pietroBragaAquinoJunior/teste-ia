# Progresso do projeto

Este arquivo é o resumo durável do que já foi entregue e do que falta. A fonte de
verdade continua sendo [`spec.md`](./spec.md), os [ADRs](./adr/) e o histórico do Git.
Atualizado em 2026-12-09.

## Concluído

### Fase 0 — Infraestrutura e autenticação
- Docker Compose com Postgres 17 e Keycloak 26.
- Realm `biblioteca`, clients `biblioteca-front` (PKCE) e `biblioteca-dev`, usuários de teste.
- API com validação de JWT, audiência, CORS e endpoint `/api/me`.
- Front com login OIDC, callback, perfil e logout.

### Fase 1a — Backend do MVP
- Migrations Flyway `V1` (usuário) e `V2` (biblioteca, livro, empréstimo).
- Entidades, repositórios, specifications, services, DTOs e controllers.
- Regras RN1–RN16: uma biblioteca por usuário, livro como cópia física, catálogo público,
  solicitação/aprovação/recusa/cancelamento/renovação/devolução, disponibilidade binária,
  prazo configurável, capa base64 até 2 MB e isolamento entre donos.
- Tratamento de erros com `ProblemDetail`.
- 26 testes automatizados.

### Fase 1b — Frontend do MVP
- **Minha biblioteca** (`/minha-biblioteca`): criar/editar biblioteca e prazo padrão.
- **Meus livros** (`/minha-biblioteca/livros`): CRUD, capa com redimensionamento,
  disponibilidade e exclusão.
- **Catálogo** (`/`): busca, filtros por biblioteca/gênero/disponibilidade e capas.
- **Detalhe do livro** (`/livros/:id`) e **páginas de bibliotecas** (`/bibliotecas`).
- **Meus empréstimos** (`/meus-emprestimos`): cancelar, renovar e devolver.
- **Empréstimos recebidos** (`/minha-biblioteca/emprestimos`): aprovar, recusar e devolver.
- Testes automatizados isolados no schema `biblioteca_test`, com `flyway clean` bloqueado.

## Pendente

### Fase 2
- Perfil e histórico detalhado do leitor.
- Relatórios do dono: acervo, empréstimos ativos, atrasados e mais emprestados.
- Notificações por e-mail (solicitação, aprovação, vencimento próximo e atraso).
- Login com Google e magic link.
- Busca global de bibliotecas/usuários.

### Fase 3
- Aquisições, doações e baixas de livros com histórico.
- Exportação do acervo em CSV.

## Como retomar o trabalho

1. Leia este arquivo, [`spec.md`](./spec.md) (seção 12 — Fases) e os ADRs.
2. Confira o que já foi entregue com `git log --oneline`.
3. Suba a infraestrutura com `docker compose up -d`.
4. Rode a API com `cd biblioteca-api && ./mvnw spring-boot:run`.
5. Rode o front com `cd biblioteca-front && npm run dev`.
6. Antes de encerrar uma etapa: `./mvnw test`, `npm run build` e teste manual/E2E do fluxo.

## Últimos marcos no Git

| Commit | Entrega |
| --- | --- |
| `fe5b3db` | Estrutura inicial: infra, autenticação, API e cadastro de livros |
| `ffc2e14` | Catálogo público, detalhe do livro e capas |
| `7b80113` | Testes isolados em schema próprio e bloqueio do `flyway clean` |
| `9528f58` | Telas de solicitações e empréstimos |
