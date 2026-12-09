<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { bibliotecasApi, livrosApi } from '@/api/bibliotecas'
import type { LivroResumo } from '@/api/types'
import { useBibliotecaStore } from '@/stores/biblioteca'

const store = useBibliotecaStore()
const route = useRoute()

const livros = ref<LivroResumo[]>([])
const carregandoLivros = ref(false)
const erro = ref('')
const sucesso = ref('')
const ocupadoId = ref<string | null>(null)

onMounted(async () => {
  await store.carregar(true)
  if (store.biblioteca) {
    await carregarLivros()
  }
  if (route.query.salvo === '1') {
    sucesso.value = 'Livro salvo com sucesso.'
  }
})

async function carregarLivros() {
  if (!store.biblioteca) {
    return
  }
  carregandoLivros.value = true
  erro.value = ''
  try {
    livros.value = await bibliotecasApi.livros(store.biblioteca.id)
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível carregar os livros.'
  } finally {
    carregandoLivros.value = false
  }
}

async function alternarDisponibilidade(livro: LivroResumo) {
  ocupadoId.value = livro.id
  erro.value = ''
  sucesso.value = ''
  try {
    const atualizado = await livrosApi.alterarDisponibilidade(livro.id, !livro.disponivel)
    livro.disponivel = atualizado.disponivel
    sucesso.value = atualizado.disponivel
      ? `"${livro.titulo}" está disponível para empréstimo.`
      : `"${livro.titulo}" foi marcado como indisponível.`
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível alterar a disponibilidade.'
  } finally {
    ocupadoId.value = null
  }
}

async function excluir(livro: LivroResumo) {
  if (!window.confirm(`Excluir "${livro.titulo}"? Esta ação não pode ser desfeita.`)) {
    return
  }

  ocupadoId.value = livro.id
  erro.value = ''
  sucesso.value = ''
  try {
    await livrosApi.excluir(livro.id)
    livros.value = livros.value.filter((item) => item.id !== livro.id)
    sucesso.value = `"${livro.titulo}" foi excluído.`
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível excluir o livro.'
  } finally {
    ocupadoId.value = null
  }
}
</script>

<template>
  <section>
    <div class="cabecalho-pagina">
      <div>
        <h1>Meus livros</h1>
        <p v-if="store.biblioteca" class="subtitulo">
          {{ store.biblioteca.nome }} · prazo padrão de {{ store.biblioteca.prazoDias }} dias
        </p>
      </div>
      <div class="acoes-pagina">
        <RouterLink to="/minha-biblioteca">Editar biblioteca</RouterLink>
        <RouterLink
          v-if="store.biblioteca"
          class="botao"
          :to="{ name: 'livro-novo' }"
        >
          Novo livro
        </RouterLink>
      </div>
    </div>

    <p v-if="store.carregando">Carregando…</p>
    <p v-else-if="store.erro" class="mensagem-erro">{{ store.erro }}</p>

    <div v-else-if="!store.biblioteca" class="cartao estado-vazio">
      <p>Você ainda não tem uma biblioteca.</p>
      <RouterLink class="botao" to="/minha-biblioteca">Criar minha biblioteca</RouterLink>
    </div>

    <template v-else>
      <p v-if="erro" class="mensagem-erro">{{ erro }}</p>
      <p v-if="sucesso" class="mensagem-sucesso">{{ sucesso }}</p>

      <p v-if="carregandoLivros">Carregando livros…</p>

      <div v-else-if="livros.length === 0" class="cartao estado-vazio">
        <p>Nenhum livro cadastrado ainda.</p>
        <RouterLink class="botao" :to="{ name: 'livro-novo' }">Cadastrar primeiro livro</RouterLink>
      </div>

      <div v-else class="tabela-wrap cartao">
        <table class="tabela">
          <thead>
            <tr>
              <th>Título / autor</th>
              <th>Gênero</th>
              <th>Ano</th>
              <th>Situação</th>
              <th class="coluna-acoes">Ações</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="livro in livros" :key="livro.id">
              <td>
                <strong>{{ livro.titulo }}</strong>
                <span class="linha-secundaria">{{ livro.autor }}</span>
              </td>
              <td>{{ livro.genero || '—' }}</td>
              <td>{{ livro.ano || '—' }}</td>
              <td>
                <span class="badge" :class="livro.disponivel ? 'badge-ok' : 'badge-off'">
                  {{ livro.disponivel ? 'Disponível' : 'Indisponível' }}
                </span>
              </td>
              <td class="coluna-acoes">
                <div class="acoes-linha">
                  <RouterLink
                    class="link-acao"
                    :to="{ name: 'livro-editar', params: { id: livro.id } }"
                  >
                    Editar
                  </RouterLink>
                  <button
                    type="button"
                    class="secundario"
                    :disabled="ocupadoId === livro.id"
                    @click="alternarDisponibilidade(livro)"
                  >
                    {{ livro.disponivel ? 'Indisponibilizar' : 'Disponibilizar' }}
                  </button>
                  <button
                    type="button"
                    class="secundario perigo"
                    :disabled="ocupadoId === livro.id"
                    @click="excluir(livro)"
                  >
                    Excluir
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <p class="observacao">
        Livros com histórico de empréstimo não podem ser excluídos; nesse caso, use a
        indisponibilidade.
      </p>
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

.acoes-pagina {
  display: flex;
  align-items: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.estado-vazio {
  text-align: center;
  padding: 2rem;
}

.linha-secundaria {
  display: block;
  color: #6b7280;
  font-size: 0.85rem;
}

.coluna-acoes {
  text-align: right;
}

.acoes-linha {
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.link-acao {
  display: inline-flex;
  align-items: center;
  padding: 0.5rem 0.25rem;
}

.observacao {
  margin-top: 1rem;
  color: #6b7280;
  font-size: 0.85rem;
}
</style>
