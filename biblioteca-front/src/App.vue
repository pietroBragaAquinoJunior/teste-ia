<script setup lang="ts">
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
</script>

<template>
  <header class="topo">
    <RouterLink class="marca" to="/">Biblioteca Particular</RouterLink>

    <nav class="acoes">
      <RouterLink to="/">Catálogo</RouterLink>
      <RouterLink to="/bibliotecas">Bibliotecas</RouterLink>
      <RouterLink v-if="auth.autenticado" to="/minha-biblioteca">Minha biblioteca</RouterLink>
      <RouterLink v-if="auth.autenticado" to="/minha-biblioteca/livros">Meus livros</RouterLink>
      <RouterLink v-if="auth.autenticado" to="/minha-biblioteca/emprestimos">
        Empréstimos recebidos
      </RouterLink>
      <RouterLink v-if="auth.autenticado" to="/meus-emprestimos">Meus empréstimos</RouterLink>
      <RouterLink v-if="auth.autenticado" to="/perfil">Meu perfil</RouterLink>

      <button v-if="!auth.autenticado" type="button" @click="auth.login()">Entrar</button>
      <template v-else>
        <span class="usuario">{{ auth.nome || auth.email }}</span>
        <button type="button" class="secundario" @click="auth.logout()">Sair</button>
      </template>
    </nav>
  </header>

  <main class="conteudo">
    <RouterView />
  </main>
</template>

<style>
:root {
  color-scheme: light;
  font-family:
    system-ui,
    -apple-system,
    'Segoe UI',
    Roboto,
    sans-serif;
  color: #1f2933;
  background: #f8f7f4;
}

* {
  box-sizing: border-box;
}

body {
  margin: 0;
  min-height: 100vh;
}

a {
  color: #8a4b2a;
}

button {
  font: inherit;
  cursor: pointer;
  border: 0;
  border-radius: 0.5rem;
  padding: 0.5rem 0.9rem;
  background: #8a4b2a;
  color: #fff;
}

button.secundario {
  background: #e7e2da;
  color: #1f2933;
}

.topo {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  padding: 1rem 1.5rem;
  border-bottom: 1px solid #e2ddd3;
  background: #fffdf9;
}

.marca {
  font-weight: 700;
  font-size: 1.1rem;
  color: #1f2933;
  text-decoration: none;
}

.acoes {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.usuario {
  font-size: 0.9rem;
  color: #52606d;
}

.conteudo {
  max-width: 960px;
  margin: 0 auto;
  padding: 2rem 1.5rem;
}

.hero h1 {
  margin-top: 0;
  font-size: clamp(1.75rem, 4vw, 2.6rem);
}

.cartao {
  background: #fffdf9;
  border: 1px solid #e2ddd3;
  border-radius: 0.75rem;
  padding: 1.25rem;
}

.formulario {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.grid-campos {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 1rem;
}

.campo {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  font-size: 0.95rem;
}

.campo > span {
  font-weight: 600;
}

.campo input,
.campo textarea,
.campo select {
  font: inherit;
  width: 100%;
  padding: 0.55rem 0.65rem;
  border: 1px solid #cfc7ba;
  border-radius: 0.45rem;
  background: #fff;
  color: inherit;
}

.campo input:focus,
.campo textarea:focus,
.campo select:focus {
  outline: 2px solid #c98b62;
  outline-offset: 1px;
}

.campo-duplo {
  grid-column: span 2;
}

.acoes-form {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 1rem;
}

.mensagem-erro {
  color: #b42318;
  background: #fef3f2;
  border: 1px solid #fecdca;
  padding: 0.6rem 0.8rem;
  border-radius: 0.45rem;
  margin: 0;
}

.mensagem-sucesso {
  color: #067647;
  background: #ecfdf3;
  border: 1px solid #abefc6;
  padding: 0.6rem 0.8rem;
  border-radius: 0.45rem;
  margin: 0;
}

.botao {
  display: inline-block;
  background: #8a4b2a;
  color: #fff;
  text-decoration: none;
  padding: 0.5rem 0.9rem;
  border-radius: 0.5rem;
}

.badge {
  display: inline-block;
  padding: 0.2rem 0.55rem;
  border-radius: 999px;
  font-size: 0.78rem;
  font-weight: 600;
}

.badge-ok {
  background: #dcfae6;
  color: #067647;
}

.badge-off {
  background: #f2f4f7;
  color: #52606d;
}

.badge-alerta {
  background: #fef0c7;
  color: #93370d;
}

.badge-neutro {
  background: #f2f4f7;
  color: #52606d;
}

.badge-erro {
  background: #fee4e2;
  color: #b42318;
}

.tabela-wrap {
  overflow-x: auto;
  padding: 0;
}

.tabela {
  width: 100%;
  border-collapse: collapse;
}

.tabela th,
.tabela td {
  padding: 0.75rem 1rem;
  text-align: left;
  border-bottom: 1px solid #eee7dc;
  vertical-align: middle;
}

.tabela thead th {
  background: #f6f1e9;
  font-size: 0.78rem;
  letter-spacing: 0.04em;
  text-transform: uppercase;
  color: #6b5d4d;
}

.tabela tbody tr:last-child td {
  border-bottom: 0;
}

button.perigo {
  color: #b42318;
}

button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

@media (max-width: 640px) {
  .grid-campos {
    grid-template-columns: 1fr;
  }

  .campo-duplo {
    grid-column: auto;
  }
}
</style>
