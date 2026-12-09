<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { bibliotecasApi } from '@/api/bibliotecas'
import type { Biblioteca } from '@/api/types'

const bibliotecas = ref<Biblioteca[]>([])
const carregando = ref(true)
const erro = ref('')
const q = ref('')

onMounted(() => {
  void buscar()
})

async function buscar() {
  carregando.value = true
  erro.value = ''
  try {
    bibliotecas.value = await bibliotecasApi.listar(q.value.trim() || undefined)
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível carregar as bibliotecas.'
  } finally {
    carregando.value = false
  }
}
</script>

<template>
  <section>
    <div class="cabecalho-pagina">
      <div>
        <h1>Bibliotecas</h1>
        <p class="subtitulo">Conheça os acervos particulares disponíveis.</p>
      </div>
      <RouterLink to="/">Ver catálogo de livros</RouterLink>
    </div>

    <form class="cartao busca" @submit.prevent="buscar">
      <label class="campo">
        <span>Buscar biblioteca</span>
        <input v-model="q" type="search" placeholder="Nome da biblioteca" />
      </label>
      <button type="submit">Buscar</button>
    </form>

    <p v-if="erro" class="mensagem-erro">{{ erro }}</p>
    <p v-else-if="carregando">Carregando bibliotecas…</p>

    <template v-else>
      <div v-if="bibliotecas.length === 0" class="cartao estado-vazio">
        <p>Nenhuma biblioteca encontrada.</p>
      </div>

      <div v-else class="grade-bibliotecas">
        <RouterLink
          v-for="biblioteca in bibliotecas"
          :key="biblioteca.id"
          class="biblioteca-card cartao"
          :to="{ name: 'biblioteca', params: { id: biblioteca.id } }"
        >
          <h2>{{ biblioteca.nome }}</h2>
          <p class="dono">de {{ biblioteca.donoNome }}</p>
          <p v-if="biblioteca.descricao" class="descricao">{{ biblioteca.descricao }}</p>
          <p class="prazo">Prazo padrão de {{ biblioteca.prazoDias }} dias</p>
        </RouterLink>
      </div>
    </template>
  </section>
</template>

<style scoped>
.cabecalho-pagina {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-start;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.subtitulo {
  margin: 0.25rem 0 0;
  color: #52606d;
}

.busca {
  display: flex;
  align-items: flex-end;
  gap: 0.75rem;
  margin-bottom: 1.5rem;
}

.busca .campo {
  flex: 1;
}

.grade-bibliotecas {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 1rem;
}

.biblioteca-card {
  text-decoration: none;
  color: inherit;
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  transition:
    transform 120ms ease,
    box-shadow 120ms ease;
}

.biblioteca-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgb(31 41 51 / 12%);
}

.biblioteca-card h2 {
  margin: 0;
  font-size: 1.1rem;
}

.dono,
.prazo {
  margin: 0;
  color: #52606d;
  font-size: 0.85rem;
}

.descricao {
  margin: 0.35rem 0;
  color: #364152;
  font-size: 0.9rem;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.estado-vazio {
  text-align: center;
  padding: 2rem;
}
</style>
