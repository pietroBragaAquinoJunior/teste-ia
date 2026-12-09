<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import EmprestimoItem from '@/components/EmprestimoItem.vue'
import { emprestimosApi } from '@/api/emprestimos'
import type { Emprestimo } from '@/api/types'

const emprestimos = ref<Emprestimo[]>([])
const carregando = ref(true)
const erro = ref('')
const mensagem = ref('')
const ocupadoId = ref<string | null>(null)

const emAberto = computed(() =>
  emprestimos.value.filter((e) => e.status === 'SOLICITADO' || e.status === 'ATIVO'),
)
const historico = computed(() =>
  emprestimos.value.filter((e) => e.status !== 'SOLICITADO' && e.status !== 'ATIVO'),
)

onMounted(() => {
  void carregar()
})

async function carregar() {
  carregando.value = true
  erro.value = ''
  try {
    emprestimos.value = await emprestimosApi.meus()
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível carregar seus empréstimos.'
  } finally {
    carregando.value = false
  }
}

async function executar(emprestimo: Emprestimo, acao: () => Promise<Emprestimo>, sucesso: string) {
  ocupadoId.value = emprestimo.id
  erro.value = ''
  mensagem.value = ''
  try {
    const atualizado = await acao()
    const indice = emprestimos.value.findIndex((item) => item.id === emprestimo.id)
    if (indice >= 0) {
      emprestimos.value[indice] = atualizado
    }
    mensagem.value = sucesso
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível concluir a ação.'
  } finally {
    ocupadoId.value = null
  }
}

function cancelar(emprestimo: Emprestimo) {
  if (!window.confirm(`Cancelar a solicitação de "${emprestimo.livroTitulo}"?`)) {
    return
  }
  void executar(
    emprestimo,
    () => emprestimosApi.cancelar(emprestimo.id),
    'Solicitação cancelada.',
  )
}

function renovar(emprestimo: Emprestimo) {
  void executar(
    emprestimo,
    () => emprestimosApi.renovar(emprestimo.id),
    'Empréstimo renovado por mais um período.',
  )
}

function devolver(emprestimo: Emprestimo) {
  if (!window.confirm(`Registrar a devolução de "${emprestimo.livroTitulo}"?`)) {
    return
  }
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
        <h1>Meus empréstimos</h1>
        <p class="subtitulo">Solicitações e empréstimos feitos por você.</p>
      </div>
      <RouterLink to="/">Ir ao catálogo</RouterLink>
    </div>

    <p v-if="erro" class="mensagem-erro">{{ erro }}</p>
    <p v-if="mensagem" class="mensagem-sucesso">{{ mensagem }}</p>

    <p v-if="carregando">Carregando empréstimos…</p>

    <template v-else>
      <h2>Em aberto</h2>
      <p v-if="emAberto.length === 0" class="cartao estado-vazio">
        Você não tem solicitações nem empréstimos em aberto.
      </p>

      <div v-else class="lista">
        <EmprestimoItem
          v-for="emprestimo in emAberto"
          :key="emprestimo.id"
          :emprestimo="emprestimo"
        >
          <button
            v-if="emprestimo.status === 'SOLICITADO'"
            type="button"
            class="secundario perigo"
            :disabled="ocupadoId === emprestimo.id"
            @click="cancelar(emprestimo)"
          >
            Cancelar solicitação
          </button>

          <template v-if="emprestimo.status === 'ATIVO'">
            <button
              type="button"
              :disabled="
                ocupadoId === emprestimo.id || emprestimo.renovacoes >= 1 || emprestimo.atrasado
              "
              :title="
                emprestimo.atrasado
                  ? 'Empréstimo atrasado não pode ser renovado'
                  : emprestimo.renovacoes >= 1
                    ? 'Este empréstimo já foi renovado'
                    : ''
              "
              @click="renovar(emprestimo)"
            >
              Renovar
            </button>
            <button
              type="button"
              class="secundario"
              :disabled="ocupadoId === emprestimo.id"
              @click="devolver(emprestimo)"
            >
              Registrar devolução
            </button>
          </template>
        </EmprestimoItem>
      </div>

      <h2>Histórico</h2>
      <p v-if="historico.length === 0" class="cartao estado-vazio">
        Nenhum empréstimo encerrado ainda.
      </p>

      <div v-else class="lista">
        <EmprestimoItem
          v-for="emprestimo in historico"
          :key="emprestimo.id"
          :emprestimo="emprestimo"
        />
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
}
</style>
