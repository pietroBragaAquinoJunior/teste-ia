<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import CapaInput from '@/components/CapaInput.vue'
import { livrosApi } from '@/api/bibliotecas'
import { ApiError } from '@/api/client'
import type { EstadoConservacao, LivroRequest } from '@/api/types'
import { useBibliotecaStore } from '@/stores/biblioteca'

interface Capa {
  base64: string
  mime: string
}

const route = useRoute()
const router = useRouter()
const store = useBibliotecaStore()

const livroId = computed(() =>
  typeof route.params.id === 'string' && route.params.id ? route.params.id : null,
)
const modoEdicao = computed(() => livroId.value !== null)

const titulo = ref('')
const autor = ref('')
const paginas = ref<string | number>('')
const isbn = ref('')
const editora = ref('')
const ano = ref<string | number>('')
const genero = ref('')
const sinopse = ref('')
const localizacao = ref('')
const conservacao = ref<EstadoConservacao | ''>('')
const capa = ref<Capa | null>(null)

const carregando = ref(true)
const salvando = ref(false)
const erro = ref('')
const errosCampos = ref<string[]>([])

const estadoConservacaoOpcoes: { valor: EstadoConservacao; rotulo: string }[] = [
  { valor: 'NOVO', rotulo: 'Novo' },
  { valor: 'BOM', rotulo: 'Bom' },
  { valor: 'REGULAR', rotulo: 'Regular' },
  { valor: 'DANIFICADO', rotulo: 'Danificado' },
]

onMounted(async () => {
  try {
    await store.carregar(true)

    if (livroId.value) {
      const livro = await livrosApi.obter(livroId.value)
      titulo.value = livro.titulo
      autor.value = livro.autor
      paginas.value = livro.paginas?.toString() ?? ''
      isbn.value = livro.isbn ?? ''
      editora.value = livro.editora ?? ''
      ano.value = livro.ano?.toString() ?? ''
      genero.value = livro.genero ?? ''
      sinopse.value = livro.sinopse ?? ''
      localizacao.value = livro.localizacao ?? ''
      conservacao.value = livro.estadoConservacao ?? ''
      capa.value =
        livro.capaBase64 && livro.capaMime
          ? { base64: livro.capaBase64, mime: livro.capaMime }
          : null
    }
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível carregar o livro.'
  } finally {
    carregando.value = false
  }
})

async function salvar() {
  erro.value = ''
  errosCampos.value = []

  if (!titulo.value.trim() || !autor.value.trim()) {
    erro.value = 'Título e autor são obrigatórios.'
    return
  }

  if (!modoEdicao.value && !store.biblioteca) {
    erro.value = 'Crie sua biblioteca antes de cadastrar um livro.'
    return
  }

  const dados: LivroRequest = {
    titulo: titulo.value.trim(),
    autor: autor.value.trim(),
    paginas: inteiroOuNulo(paginas.value),
    isbn: textoOuNulo(isbn.value),
    editora: textoOuNulo(editora.value),
    ano: inteiroOuNulo(ano.value),
    genero: textoOuNulo(genero.value),
    sinopse: textoOuNulo(sinopse.value),
    localizacao: textoOuNulo(localizacao.value),
    estadoConservacao: conservacao.value || null,
    capaBase64: capa.value?.base64 ?? null,
    capaMime: capa.value?.mime ?? null,
  }

  salvando.value = true
  try {
    if (livroId.value) {
      await livrosApi.atualizar(livroId.value, dados)
    } else if (store.biblioteca) {
      await livrosApi.criar(store.biblioteca.id, dados)
    }
    await router.push({ name: 'meus-livros', query: { salvo: '1' } })
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível salvar o livro.'
    if (e instanceof ApiError && e.problem?.erros) {
      errosCampos.value = e.problem.erros.map((item) => `${item.campo}: ${item.mensagem}`)
    }
  } finally {
    salvando.value = false
  }
}

function inteiroOuNulo(valor: string | number | null): number | null {
  if (valor === null || valor === '') {
    return null
  }
  if (typeof valor === 'number') {
    return Number.isFinite(valor) ? Math.trunc(valor) : null
  }
  const limpo = valor.trim()
  if (!limpo) {
    return null
  }
  const numero = Number(limpo)
  return Number.isFinite(numero) ? Math.trunc(numero) : null
}

function textoOuNulo(valor: string): string | null {
  const limpo = valor.trim()
  return limpo || null
}
</script>

<template>
  <section>
    <div class="cabecalho-pagina">
      <h1>{{ modoEdicao ? 'Editar livro' : 'Novo livro' }}</h1>
      <RouterLink to="/minha-biblioteca/livros">Voltar para meus livros</RouterLink>
    </div>

    <p v-if="carregando">Carregando…</p>

    <div v-else-if="!modoEdicao && !store.biblioteca" class="cartao estado-vazio">
      <p>Você precisa de uma biblioteca para cadastrar livros.</p>
      <RouterLink class="botao" to="/minha-biblioteca">Criar minha biblioteca</RouterLink>
    </div>

    <form v-else class="cartao formulario" @submit.prevent="salvar">
      <div class="grid-campos">
        <label class="campo campo-duplo">
          <span>Título *</span>
          <input v-model="titulo" type="text" maxlength="200" required />
        </label>

        <label class="campo campo-duplo">
          <span>Autor *</span>
          <input v-model="autor" type="text" maxlength="150" required />
        </label>

        <label class="campo">
          <span>Páginas</span>
          <input v-model="paginas" type="number" min="1" />
        </label>

        <label class="campo">
          <span>Ano</span>
          <input v-model="ano" type="number" min="1" max="2100" />
        </label>

        <label class="campo">
          <span>Gênero</span>
          <input v-model="genero" type="text" maxlength="80" />
        </label>

        <label class="campo">
          <span>Editora</span>
          <input v-model="editora" type="text" maxlength="120" />
        </label>

        <label class="campo">
          <span>ISBN</span>
          <input v-model="isbn" type="text" maxlength="20" />
        </label>

        <label class="campo">
          <span>Localização</span>
          <input v-model="localizacao" type="text" maxlength="120" />
        </label>

        <label class="campo">
          <span>Estado de conservação</span>
          <select v-model="conservacao">
            <option value="">Não informado</option>
            <option
              v-for="opcao in estadoConservacaoOpcoes"
              :key="opcao.valor"
              :value="opcao.valor"
            >
              {{ opcao.rotulo }}
            </option>
          </select>
        </label>

        <label class="campo campo-duplo">
          <span>Sinopse</span>
          <textarea v-model="sinopse" rows="4"></textarea>
        </label>
      </div>

      <CapaInput v-model="capa" />

      <p v-if="erro" class="mensagem-erro">{{ erro }}</p>
      <ul v-if="errosCampos.length" class="mensagem-erro lista-erros">
        <li v-for="item in errosCampos" :key="item">{{ item }}</li>
      </ul>

      <div class="acoes-form">
        <button type="submit" :disabled="salvando">
          {{ salvando ? 'Salvando…' : modoEdicao ? 'Salvar alterações' : 'Cadastrar livro' }}
        </button>
        <RouterLink to="/minha-biblioteca/livros">Cancelar</RouterLink>
      </div>
    </form>
  </section>
</template>

<style scoped>
.cabecalho-pagina {
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.estado-vazio {
  text-align: center;
  padding: 2rem;
}

.lista-erros {
  padding-left: 1.25rem;
}
</style>
