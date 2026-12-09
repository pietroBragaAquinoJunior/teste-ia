<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { bibliotecasApi, livrosApi } from '@/api/bibliotecas'
import type { Biblioteca, Livro } from '@/api/types'
import { useAuthStore } from '@/stores/auth'
import { capaParaPreview } from '@/utils/capa'

const route = useRoute()
const auth = useAuthStore()

const livro = ref<Livro | null>(null)
const biblioteca = ref<Biblioteca | null>(null)
const carregando = ref(true)
const erro = ref('')
const solicitando = ref(false)
const mensagem = ref('')
const erroAcao = ref('')

const capa = computed(() => (livro.value ? capaParaPreview(livro.value.capaBase64, livro.value.capaMime) : null))
const ehDono = computed(
  () => !!auth.user && !!biblioteca.value && auth.user.profile.sub === biblioteca.value.donoId,
)

onMounted(async () => {
  const id = typeof route.params.id === 'string' ? route.params.id : ''
  if (!id) {
    erro.value = 'Livro não encontrado.'
    carregando.value = false
    return
  }

  try {
    livro.value = await livrosApi.obter(id)
    biblioteca.value = await bibliotecasApi.obter(livro.value.bibliotecaId)
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível carregar o livro.'
  } finally {
    carregando.value = false
  }
})

function entrarParaSolicitar() {
  void auth.login(route.fullPath)
}

async function solicitar() {
  if (!livro.value) {
    return
  }
  solicitando.value = true
  erroAcao.value = ''
  mensagem.value = ''
  try {
    await livrosApi.solicitar(livro.value.id)
    mensagem.value = 'Solicitação enviada ao dono da biblioteca. Você será avisado quando ela for respondida.'
  } catch (e) {
    erroAcao.value = e instanceof Error ? e.message : 'Não foi possível solicitar o empréstimo.'
  } finally {
    solicitando.value = false
  }
}
</script>

<template>
  <section>
    <p v-if="carregando">Carregando livro…</p>
    <p v-else-if="erro" class="mensagem-erro">{{ erro }}</p>

    <template v-else-if="livro">
      <div class="volta">
        <RouterLink :to="{ name: 'catalogo' }">← Voltar ao catálogo</RouterLink>
        <RouterLink v-if="biblioteca" :to="{ name: 'biblioteca', params: { id: biblioteca.id } }">
          Ver a biblioteca {{ biblioteca.nome }}
        </RouterLink>
      </div>

      <article class="detalhe">
        <div class="capa">
          <img v-if="capa" :src="capa" :alt="`Capa de ${livro.titulo}`" />
          <div v-else class="capa-vazia" aria-hidden="true">📖</div>
        </div>

        <div class="info">
          <header class="titulo">
            <h1>{{ livro.titulo }}</h1>
            <p class="autor">{{ livro.autor }}</p>
            <span class="badge" :class="livro.disponivel ? 'badge-ok' : 'badge-off'">
              {{ livro.disponivel ? 'Disponível' : 'Indisponível' }}
            </span>
          </header>

          <p v-if="livro.sinopse" class="sinopse">{{ livro.sinopse }}</p>

          <dl class="metadados">
            <template v-if="livro.editora">
              <dt>Editora</dt>
              <dd>{{ livro.editora }}</dd>
            </template>
            <template v-if="livro.ano">
              <dt>Ano</dt>
              <dd>{{ livro.ano }}</dd>
            </template>
            <template v-if="livro.genero">
              <dt>Gênero</dt>
              <dd>{{ livro.genero }}</dd>
            </template>
            <template v-if="livro.paginas">
              <dt>Páginas</dt>
              <dd>{{ livro.paginas }}</dd>
            </template>
            <template v-if="livro.isbn">
              <dt>ISBN</dt>
              <dd>{{ livro.isbn }}</dd>
            </template>
            <template v-if="livro.estadoConservacao">
              <dt>Conservação</dt>
              <dd>{{ livro.estadoConservacao }}</dd>
            </template>
            <template v-if="biblioteca">
              <dt>Biblioteca</dt>
              <dd>
                <RouterLink :to="{ name: 'biblioteca', params: { id: biblioteca.id } }">
                  {{ biblioteca.nome }}
                </RouterLink>
                · {{ biblioteca.donoNome }}
              </dd>
            </template>
            <template v-if="livro.localizacao">
              <dt>Localização</dt>
              <dd>{{ livro.localizacao }}</dd>
            </template>
          </dl>

          <p v-if="mensagem" class="mensagem-sucesso">
            {{ mensagem }}
            <RouterLink :to="{ name: 'meus-emprestimos' }">Ver meus empréstimos</RouterLink>
          </p>
          <p v-if="erroAcao" class="mensagem-erro">{{ erroAcao }}</p>

          <div class="acoes">
            <template v-if="ehDono">
              <RouterLink class="botao" :to="{ name: 'livro-editar', params: { id: livro.id } }">
                Editar livro
              </RouterLink>
              <span class="nota">Este livro pertence à sua biblioteca.</span>
            </template>

            <template v-else-if="!livro.disponivel">
              <span class="nota">Este livro não está disponível para empréstimo no momento.</span>
            </template>

            <template v-else-if="!auth.autenticado">
              <button type="button" @click="entrarParaSolicitar">Entrar para solicitar</button>
              <span class="nota">É preciso estar logado para solicitar um empréstimo.</span>
            </template>

            <template v-else>
              <button type="button" :disabled="solicitando || !!mensagem" @click="solicitar">
                {{ solicitando ? 'Enviando…' : mensagem ? 'Solicitação enviada' : 'Solicitar empréstimo' }}
              </button>
            </template>
          </div>
        </div>
      </article>
    </template>
  </section>
</template>

<style scoped>
.volta {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 1rem;
  font-size: 0.9rem;
}

.detalhe {
  display: grid;
  grid-template-columns: 240px minmax(0, 1fr);
  gap: 2rem;
  align-items: start;
}

.capa {
  aspect-ratio: 2 / 3;
  border-radius: 0.75rem;
  overflow: hidden;
  border: 1px solid #e2ddd3;
  background: #f3efe8;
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
  font-size: 4rem;
  color: #b8ab98;
}

.titulo h1 {
  margin: 0;
  font-size: clamp(1.5rem, 3vw, 2.2rem);
}

.autor {
  margin: 0.25rem 0 0.75rem;
  color: #52606d;
  font-size: 1.05rem;
}

.sinopse {
  color: #364152;
  line-height: 1.6;
}

.metadados {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr);
  gap: 0.4rem 1rem;
  margin: 1.25rem 0;
  font-size: 0.92rem;
}

.metadados dt {
  color: #6b7280;
}

.metadados dd {
  margin: 0;
}

.acoes {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 0.5rem;
  margin-top: 1.5rem;
}

.nota {
  color: #6b7280;
  font-size: 0.88rem;
}

@media (max-width: 640px) {
  .detalhe {
    grid-template-columns: 1fr;
  }

  .capa {
    max-width: 200px;
  }
}
</style>
