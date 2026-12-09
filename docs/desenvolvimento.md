# Desenvolvimento

## Pré-requisitos

- Docker e Docker Compose
- Java 27 (o `mvnw` cuida do Maven)
- Node 22+ (recomendado 24)

## 1. Subir a infraestrutura

```bash
docker compose up -d
```

Sobe:

| Serviço | Endereço |
| --- | --- |
| PostgreSQL | `localhost:5432` (banco `biblioteca`) |
| Keycloak | http://localhost:8180 |
| Console do Keycloak | http://localhost:8180/admin (`admin` / `admin`) |

O realm `biblioteca` é importado automaticamente na primeira subida. Usuários de teste:

| Usuário | Senha | E-mail | Papel no teste |
| --- | --- | --- | --- |
| `dono` | `dono123` | dono@example.com | dono de biblioteca |
| `leitor` | `leitor123` | leitor@example.com | leitor |
| `dono2` | `dono123` | dono2@example.com | segundo dono |
| `leitor2` | `leitor123` | leitor2@example.com | segundo leitor |
| `leitor3` | `leitor123` | leitor3@example.com | terceiro leitor |

O console administrativo do Keycloak é separado dos usuários do app:

- URL: http://localhost:8180/admin
- Realm: **master** (não `biblioteca`)
- Usuário/senha: `admin` / `admin`

Essas credenciais de admin vêm de `KC_BOOTSTRAP_ADMIN_USERNAME` e
`KC_BOOTSTRAP_ADMIN_PASSWORD` no `docker-compose.yml` e valem apenas para desenvolvimento.

Se o volume `postgres-data` já existir e o realm não aparecer, rode:

```bash
docker compose down -v
docker compose up -d
```

## 2. Rodar a API

```bash
cd biblioteca-api
./mvnw spring-boot:run
```

A API sobe em http://localhost:8080. O Flyway aplica as migrations e o Hibernate valida o
schema.

## 3. Rodar o front

```bash
cd biblioteca-front
npm install
npm run dev
```

O front sobe em http://localhost:5173. Copie `.env.example` para `.env.local` se quiser
trocar as URLs padrão.

## 4. Testar o login manualmente

1. Abra http://localhost:5173.
2. Clique em **Entrar** e use `dono` / `dono123`.
3. Você volta para `/perfil`, que chama `GET /api/me` com o token do Keycloak.
4. Na primeira vez, acesse **Minha biblioteca** no menu para criar sua biblioteca.
   Depois use **Meus livros** para cadastrar o primeiro livro, com capa opcional.
5. O **Catálogo** e a página de **Bibliotecas** são públicos: funcionam sem login.
   Clique em um livro para abrir o detalhe; o leitor logado pode solicitar o empréstimo ali.
   A capa é servida por `GET /api/livros/{id}/capa` (público).
6. Para acompanhar o empréstimo:
   - como leitor, use **Meus empréstimos** para cancelar, renovar ou registrar a devolução;
   - como dono, use **Empréstimos recebidos** para aprovar/recusar solicitações e registrar
     devoluções.
   Aprovar uma solicitação marca o livro como indisponível e recusa automaticamente as demais
   solicitações pendentes do mesmo livro.

## 5. Testar a API sem o front

O realm inclui o client `biblioteca-dev`, habilitado só para testes locais via password
grant:

```bash
TOKEN=$(curl -s \
  -d 'client_id=biblioteca-dev' \
  -d 'username=dono' \
  -d 'password=dono123' \
  -d 'grant_type=password' \
  http://localhost:8180/realms/biblioteca/protocol/openid-connect/token \
  | jq -r .access_token)

curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/me | jq
```

## Comandos úteis

```bash
docker compose logs -f keycloak     # acompanhar o Keycloak
docker compose down                 # parar a infraestrutura
cd biblioteca-api && ./mvnw test    # testes da API; usam o schema isolado biblioteca_test
cd biblioteca-front && npm run test:unit
cd biblioteca-front && npm run build
```

Os testes da API **não tocam** nas tabelas de desenvolvimento/produção: o perfil `test`
aponta para o schema `biblioteca_test` no Postgres local e o Flyway está com
`clean-disabled=true`. Ainda assim, nunca rode a suíte apontando `SPRING_DATASOURCE_URL`
para um banco real.
