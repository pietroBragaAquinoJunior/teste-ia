# Stack: Vue, Spring Boot, Keycloak e PostgreSQL em Docker Compose

O front é uma aplicação **Vue** e o back é uma API **Spring Boot**. A autenticação é delegada ao **Keycloak** e os dados ficam no **PostgreSQL**; tudo sobe via **Docker Compose**. São duas aplicações distintas (`biblioteca-front` e `biblioteca-api`), num **monorepo**, compartilhando o mesmo Keycloak e banco.

**Considered Options**: Next.js + Prisma (descartado por preferência de stack); autenticação própria (descartada: Keycloak já entrega login, verificação de e-mail e OIDC).
