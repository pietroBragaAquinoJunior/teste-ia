<script setup lang="ts">
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
</script>

<template>
  <section class="hero">
    <h1>Bibliotecas particulares, sem planilha</h1>
    <p>Consulte acervos, solicite um livro e acompanhe prazos de devolução.</p>

    <button v-if="!auth.autenticado" type="button" @click="auth.login()">
      Entrar com Keycloak
    </button>
    <RouterLink v-else to="/perfil">Ver meu perfil</RouterLink>
  </section>
</template>
