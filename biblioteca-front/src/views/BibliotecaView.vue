<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import LivroCard from '@/components/LivroCard.vue'
import { bibliotecasApi } from '@/api/bibliotecas'
import type { Biblioteca, LivroResumo } from '@/api/types'

type Disponibilidade = 'todos' | 'disponivel' | 'indisponivel'

const route = useRoute()

const biblioteca = ref<Biblioteca | null>(null)
const livros = ref<LivroResumo[]>([])
const generos = ref<string[]>([])
const carregando = ref(true)
const carregandoLivros = ref(false)
const erro = ref('')

const q = ref('')
const genero = ref('')
const disponibilidade = ref<Disponibilidade>('todos')

onMounted(async () => {
  const id = typeof route.params.id === 'string' ? route.params.id : ''
  if (!id) {
    erro.value = 'Biblioteca não encontrada.'
    carregando.value = false
    return
  }

  try {
    const [dados, lista] = await Promise.all([
      bibliotecasApi.obter(id),
      bibliotecasApi.livros(id),
    ])
    biblioteca.value = dados
    livros.value = lista
    generos.value = [
      ...new Set(lista.map((livro) => livro.genero).filter((g): g is string => !!g)),
    ].sort((a, b) => a.localeCompare(b, 'pt-BR'))
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível carregar a biblioteca.'
  } finally {
    carregando.value = false
  }
})

async function aplicar() {
  if (!biblioteca.value) {
    return
  }
  carregandoLivros.value = true
  erro.value = ''
  try {
    livros.value = await bibliotecasApi.livros(biblioteca.value.id, {
      q: q.value.trim() || undefined,
      genero: genero.value || undefined,
      disponivel: disponibilidade.value === 'todos' ? undefined : disponibilidade.value === 'disponivel',
    })
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível buscar os livros.'
  } finally {
    carregandoLivros.value = false
  }
}
</script>

<template>
  <section>
    <p v-if="carregando">Carregando biblioteca…</p>
    <p v-else-if="erro && !biblioteca" class="mensagem-erro">{{ erro }}</p>

    <template v-else-if="biblioteca">
      <div class="volta">
        <RouterLink to="/bibliotecas">← Todas as bibliotecas</RouterLink>
      </div>

      <header class="cabecalho cartao">
        <h1>{{ biblioteca.nome }}</h1>
        <p class="dono">Biblioteca particular de {{ biblioteca.donoNome }}</p>
        <p v-if="biblioteca.descricao" class="descricao">{{ biblioteca.descricao }}</p>
        <p class="prazo">Prazo padrão de empréstimo: {{ biblioteca.prazoDias }} dias.</p>
      </header>

      <form class="cartao filtros" @submit.prevent="aplicar">
        <label class="campo campo-busca">
          <span>Buscar no acervo</span>
          <input v-model="q" type="search" placeholder="Título, autor ou ISBN" />
        </label>

        <label class="campo">
          <span>Gênero</span>
          <select v-model="genero" @change="aplicar">
            <option value="">Todos</option>
            <option v-for="opcao in generos" :key="opcao" :value="opcao">{{ opcao }}</option>
          </select>
        </label>

        <label class="campo">
          <span>Disponibilidade</span>
          <select v-model="disponibilidade" @change="aplicar">
            <option value="todos">Todos</option>
            <option value="disponivel">Disponíveis</option>
            <option value="indisponivel">Indisponíveis</option>
          </select>
        </label>

        <button type="submit">Buscar</button>
      </form>

      <p v-if="erro" class="mensagem-erro">{{ erro }}</p>
      <p v-else-if="carregandoLivros">Carregando acervo…</p>

      <template v-else>
        <p class="contagem">
          {{ livros.length }} {{ livros.length === 1 ? 'livro' : 'livros' }} no acervo
        </p>

        <div v-if="livros.length === 0" class="cartao estado-vazio">
          <p>Nenhum livro encontrado com esses filtros.</p>
        </div>

        <div v-else class="grade-livros">
          <LivroCard v-for="livro in livros" :key="livro.id" :livro="livro" />
        </div>
      </template>
    </template>
  </section>
</template>

<style scoped>
.volta {
  margin-bottom: 1rem;
  font-size: 0.9rem;
}

.cabecalho {
  margin-bottom: 1rem;
}

.cabecalho h1 {
  margin: 0;
  font-size: clamp(1.4rem, 3vw, 2rem);
}

.dono {
  margin: 0.25rem 0 0;
  color: #52606d;
}

.descricao {
  margin: 0.75rem 0 0;
  color: #364152;
  line-height: 1.5;
}

.prazo {
  margin: 0.75rem 0 0;
  color: #6b7280;
  font-size: 0.85rem;
}

.filtros {
  display: grid;
  grid-template-columns: minmax(0, 2fr) repeat(2, minmax(0, 1fr)) auto;
  align-items: end;
  gap: 0.75rem;
  margin-bottom: 1.25rem;
}

.contagem {
  color: #52606d;
  margin-bottom: 0.75rem;
}

.grade-livros {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(170px, 1fr));
  gap: 1rem;
}

.estado-vazio {
  text-align: center;
  padding: 2rem;
}

@media (max-width: 760px) {
  .filtros {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .campo-busca {
    grid-column: span 2;
  }
}

@media (max-width: 520px) {
  .filtros {
    grid-template-columns: 1fr;
  }

  .campo-busca {
    grid-column: auto;
  }
}
</style>
