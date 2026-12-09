<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import EmprestimoItem from '@/components/EmprestimoItem.vue'
import { ApiError } from '@/api/client'
import { emprestimosApi } from '@/api/emprestimos'
import type { Emprestimo } from '@/api/types'

const solicitacoes = ref<Emprestimo[]>([])
const recebidos = ref<Emprestimo[]>([])
const carregando = ref(true)
const erro = ref('')
const mensagem = ref('')
const ocupadoId = ref<string | null>(null)
const semBiblioteca = ref(false)

const naoPendentes = computed(() => recebidos.value.filter((e) => e.status !== 'SOLICITADO'))

onMounted(() => {
  void carregar()
})

async function carregar() {
  carregando.value = true
  erro.value = ''
  try {
    const [pendentes, todos] = await Promise.all([
      emprestimosApi.solicitacoesRecebidas(),
      emprestimosApi.recebidos(),
    ])
    solicitacoes.value = pendentes
    recebidos.value = todos
  } catch (e) {
    if (e instanceof ApiError && e.status === 404) {
      semBiblioteca.value = true
    } else {
      erro.value = e instanceof Error ? e.message : 'Não foi possível carregar os empréstimos.'
    }
  } finally {
    carregando.value = false
  }
}

async function executar(emprestimo: Emprestimo, acao: () => Promise<Emprestimo>, sucesso: string) {
  ocupadoId.value = emprestimo.id
  erro.value = ''
  mensagem.value = ''
  try {
    await acao()
    mensagem.value = sucesso
    await carregar()
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível concluir a ação.'
  } finally {
    ocupadoId.value = null
  }
}

function aprovar(emprestimo: Emprestimo) {
  void executar(
    emprestimo,
    () => emprestimosApi.aprovar(emprestimo.id),
    `Empréstimo de "${emprestimo.livroTitulo}" aprovado para ${emprestimo.leitorNome}.`,
  )
}

function recusar(emprestimo: Emprestimo) {
  if (!window.confirm(`Recusar a solicitação de ${emprestimo.leitorNome} para "${emprestimo.livroTitulo}"?`)) {
    return
  }
  void executar(
    emprestimo,
    () => emprestimosApi.recusar(emprestimo.id),
    'Solicitação recusada.',
  )
}

function devolver(emprestimo: Emprestimo) {
  void executar(
    emprestimo,
    () => emprestimosApi.devolver(emprestimo.id),
    'Devolução registrada. O livro voltou a ficar disponível.',
  )
}
</script>

<template>
  <section>
    <div class="cabecalho-pagina">
      <div>
        <h1>Empréstimos recebidos</h1>
        <p class="subtitulo">Aprove solicitações e acompanhe os empréstimos da sua biblioteca.</p>
      </div>
      <RouterLink to="/minha-biblioteca">Editar biblioteca</RouterLink>
    </div>

    <p v-if="erro" class="mensagem-erro">{{ erro }}</p>
    <p v-if="mensagem" class="mensagem-sucesso">{{ mensagem }}</p>

    <p v-if="carregando">Carregando…</p>

    <div v-else-if="semBiblioteca" class="cartao estado-vazio">
      <p>Você ainda não tem uma biblioteca.</p>
      <RouterLink class="botao" to="/minha-biblioteca">Criar minha biblioteca</RouterLink>
    </div>

    <template v-else>
      <h2>Solicitações pendentes</h2>
      <p v-if="solicitacoes.length === 0" class="cartao estado-vazio">
        Nenhuma solicitação aguardando resposta.
      </p>

      <div v-else class="lista">
        <EmprestimoItem
          v-for="emprestimo in solicitacoes"
          :key="emprestimo.id"
          :emprestimo="emprestimo"
          mostrar-leitor
        >
          <button type="button" :disabled="ocupadoId === emprestimo.id" @click="aprovar(emprestimo)">
            Aprovar
          </button>
          <button
            type="button"
            class="secundario perigo"
            :disabled="ocupadoId === emprestimo.id"
            @click="recusar(emprestimo)"
          >
            Recusar
          </button>
        </EmprestimoItem>
      </div>

      <h2>Empréstimos e histórico</h2>
      <p v-if="naoPendentes.length === 0" class="cartao estado-vazio">
        Nenhum empréstimo em andamento ou encerrado.
      </p>

      <div v-else class="lista">
        <EmprestimoItem
          v-for="emprestimo in naoPendentes"
          :key="emprestimo.id"
          :emprestimo="emprestimo"
          mostrar-leitor
        >
          <button
            v-if="emprestimo.status === 'ATIVO'"
            type="button"
            class="secundario"
            :disabled="ocupadoId === emprestimo.id"
            @click="devolver(emprestimo)"
          >
            Registrar devolução
          </button>
        </EmprestimoItem>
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

h2 {
  font-size: 1.15rem;
  margin: 1.5rem 0 0.75rem;
}

.lista {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.estado-vazio {
  color: #52606d;
  padding: 1.25rem;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 0.75rem;
}
</style>
