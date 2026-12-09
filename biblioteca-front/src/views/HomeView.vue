<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import LivroCard from '@/components/LivroCard.vue'
import { bibliotecasApi, livrosApi, type FiltrosLivro } from '@/api/bibliotecas'
import type { Biblioteca, LivroResumo } from '@/api/types'

type Disponibilidade = 'todos' | 'disponivel' | 'indisponivel'

const livros = ref<LivroResumo[]>([])
const bibliotecas = ref<Biblioteca[]>([])
const generos = ref<string[]>([])
const carregando = ref(true)
const erro = ref('')

const q = ref('')
const bibliotecaId = ref('')
const genero = ref('')
const disponibilidade = ref<Disponibilidade>('todos')

const temFiltros = computed(
  () => q.value.trim() !== '' || bibliotecaId.value !== '' || genero.value !== '',
)

function filtrosAtuais(): FiltrosLivro & { bibliotecaId?: string } {
  return {
    q: q.value.trim() || undefined,
    bibliotecaId: bibliotecaId.value || undefined,
    genero: genero.value || undefined,
    disponivel: disponibilidade.value === 'todos' ? undefined : disponibilidade.value === 'disponivel',
  }
}

onMounted(async () => {
  carregando.value = true
  erro.value = ''
  try {
    const [listaBibliotecas, listaInicial] = await Promise.all([
      bibliotecasApi.listar(),
      livrosApi.buscar(),
    ])
    bibliotecas.value = listaBibliotecas
    livros.value = listaInicial
    generos.value = [...new Set(listaInicial.map((livro) => livro.genero).filter((g): g is string => !!g))].sort(
      (a, b) => a.localeCompare(b, 'pt-BR'),
    )
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível carregar o catálogo.'
  } finally {
    carregando.value = false
  }
})

async function aplicar() {
  carregando.value = true
  erro.value = ''
  try {
    livros.value = await livrosApi.buscar(filtrosAtuais())
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível buscar os livros.'
  } finally {
    carregando.value = false
  }
}

function limpar() {
  q.value = ''
  bibliotecaId.value = ''
  genero.value = ''
  disponibilidade.value = 'todos'
  void aplicar()
}
</script>

<template>
  <section>
    <div class="hero">
      <h1>Bibliotecas particulares, sem planilha</h1>
      <p>Consulte acervos, encontre um livro e solicite um empréstimo.</p>
    </div>

    <form class="cartao filtros" @submit.prevent="aplicar">
      <label class="campo campo-busca">
        <span>Buscar</span>
        <input v-model="q" type="search" placeholder="Título, autor ou ISBN" />
      </label>

      <label class="campo">
        <span>Biblioteca</span>
        <select v-model="bibliotecaId" @change="aplicar">
          <option value="">Todas</option>
          <option v-for="biblioteca in bibliotecas" :key="biblioteca.id" :value="biblioteca.id">
            {{ biblioteca.nome }}
          </option>
        </select>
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

      <div class="acoes-filtro">
        <button type="submit">Buscar</button>
        <button v-if="temFiltros" type="button" class="secundario" @click="limpar">
          Limpar
        </button>
      </div>
    </form>

    <p v-if="erro" class="mensagem-erro">{{ erro }}</p>
    <p v-else-if="carregando">Carregando catálogo…</p>

    <template v-else>
      <div class="resultado-topo">
        <p>
          {{ livros.length }}
          {{ livros.length === 1 ? 'livro encontrado' : 'livros encontrados' }}
        </p>
        <RouterLink to="/bibliotecas">Ver bibliotecas</RouterLink>
      </div>

      <div v-if="livros.length === 0" class="cartao estado-vazio">
        <p v-if="temFiltros">Nenhum livro corresponde à busca.</p>
        <p v-else>Ainda não há livros no catálogo.</p>
        <button v-if="temFiltros" type="button" class="secundario" @click="limpar">
          Limpar filtros
        </button>
      </div>

      <div v-else class="grade-livros">
        <LivroCard v-for="livro in livros" :key="livro.id" :livro="livro" />
      </div>
    </template>
  </section>
</template>

<style scoped>
.hero {
  margin-bottom: 1.5rem;
}

.hero p {
  color: #52606d;
  margin-bottom: 0;
}

.filtros {
  display: grid;
  grid-template-columns: minmax(0, 2fr) repeat(3, minmax(0, 1fr)) auto;
  align-items: end;
  gap: 0.75rem;
  margin-bottom: 1.5rem;
}

.acoes-filtro {
  display: flex;
  gap: 0.5rem;
}

.resultado-topo {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 0.75rem;
  color: #52606d;
}

.grade-livros {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(170px, 1fr));
  gap: 1rem;
}

.estado-vazio {
  text-align: center;
  padding: 2rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1rem;
}

@media (max-width: 820px) {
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
