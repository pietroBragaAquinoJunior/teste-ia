<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { apiFetch } from '@/api/client'

interface Usuario {
  id: string
  email: string
  nome: string
  criadoEm: string
}

const usuario = ref<Usuario | null>(null)
const carregando = ref(true)
const erro = ref('')

onMounted(async () => {
  try {
    usuario.value = await apiFetch<Usuario>('/api/me')
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível carregar o perfil.'
  } finally {
    carregando.value = false
  }
})
</script>

<template>
  <section>
    <h1>Meu perfil</h1>

    <p v-if="carregando">Carregando…</p>
    <p v-else-if="erro">{{ erro }}</p>
    <dl v-else-if="usuario">
      <dt>Nome</dt>
      <dd>{{ usuario.nome }}</dd>
      <dt>E-mail</dt>
      <dd>{{ usuario.email }}</dd>
      <dt>Desde</dt>
      <dd>{{ new Date(usuario.criadoEm).toLocaleString('pt-BR') }}</dd>
    </dl>
  </section>
</template>
