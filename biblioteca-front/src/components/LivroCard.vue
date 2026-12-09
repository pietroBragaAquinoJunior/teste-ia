<script setup lang="ts">
import { ref } from 'vue'
import { capaUrl } from '@/api/bibliotecas'
import type { LivroResumo } from '@/api/types'

defineProps<{
  livro: LivroResumo
}>()

const capaFalhou = ref(false)
</script>

<template>
  <RouterLink class="livro-card cartao" :to="{ name: 'livro-detalhe', params: { id: livro.id } }">
    <div class="capa">
      <img
        v-if="livro.temCapa && !capaFalhou"
        :src="capaUrl(livro.id)"
        :alt="`Capa de ${livro.titulo}`"
        loading="lazy"
        @error="capaFalhou = true"
      />
      <div v-else class="capa-vazia" aria-hidden="true">📖</div>
    </div>

    <div class="dados">
      <h3>{{ livro.titulo }}</h3>
      <p class="autor">{{ livro.autor }}</p>
      <p class="meta">
        <span v-if="livro.genero">{{ livro.genero }}</span>
        <span v-if="livro.genero && livro.ano">·</span>
        <span v-if="livro.ano">{{ livro.ano }}</span>
      </p>
      <p class="biblioteca">em {{ livro.bibliotecaNome }}</p>
      <span class="badge" :class="livro.disponivel ? 'badge-ok' : 'badge-off'">
        {{ livro.disponivel ? 'Disponível' : 'Indisponível' }}
      </span>
    </div>
  </RouterLink>
</template>

<style scoped>
.livro-card {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  padding: 0.75rem;
  text-decoration: none;
  color: inherit;
  transition:
    transform 120ms ease,
    box-shadow 120ms ease;
}

.livro-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgb(31 41 51 / 12%);
}

.capa {
  aspect-ratio: 2 / 3;
  border-radius: 0.5rem;
  overflow: hidden;
  background: #f3efe8;
  border: 1px solid #e2ddd3;
}

.capa img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.capa-vazia {
  width: 100%;
  height: 100%;
  display: grid;
  place-items: center;
  font-size: 2.5rem;
  color: #b8ab98;
}

.dados h3 {
  margin: 0;
  font-size: 1rem;
  line-height: 1.3;
}

.autor {
  margin: 0.15rem 0 0;
  color: #52606d;
  font-size: 0.9rem;
}

.meta {
  margin: 0.15rem 0 0;
  color: #6b7280;
  font-size: 0.8rem;
  display: flex;
  gap: 0.3rem;
}

.biblioteca {
  margin: 0.1rem 0 0.5rem;
  color: #6b7280;
  font-size: 0.8rem;
}
</style>
