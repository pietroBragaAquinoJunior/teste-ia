<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { useBibliotecaStore } from '@/stores/biblioteca'

const store = useBibliotecaStore()

const nome = ref('')
const descricao = ref('')
const prazoDias = ref(14)
const salvando = ref(false)
const erro = ref('')
const sucesso = ref('')

onMounted(async () => {
  await store.carregar(true)
  preencher()
})

watch(
  () => store.biblioteca,
  () => preencher(),
)

function preencher() {
  if (!store.biblioteca) {
    return
  }
  nome.value = store.biblioteca.nome
  descricao.value = store.biblioteca.descricao ?? ''
  prazoDias.value = store.biblioteca.prazoDias
}

async function salvar() {
  erro.value = ''
  sucesso.value = ''

  if (!nome.value.trim()) {
    erro.value = 'Informe o nome da biblioteca.'
    return
  }

  salvando.value = true
  try {
    const eraNova = !store.biblioteca
    await store.salvar({
      nome: nome.value.trim(),
      descricao: descricao.value.trim() || null,
      prazoDias: prazoDias.value,
    })
    sucesso.value = eraNova ? 'Biblioteca criada com sucesso.' : 'Biblioteca atualizada.'
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível salvar a biblioteca.'
  } finally {
    salvando.value = false
  }
}
</script>

<template>
  <section>
    <h1>Minha biblioteca</h1>

    <p v-if="store.carregando">Carregando…</p>
    <p v-else-if="store.erro" class="mensagem-erro">{{ store.erro }}</p>

    <template v-else>
      <p v-if="!store.biblioteca" class="introducao">
        Você ainda não tem uma biblioteca. Crie a sua para começar a cadastrar livros.
      </p>

      <form class="cartao formulario" @submit.prevent="salvar">
        <label class="campo">
          <span>Nome da biblioteca *</span>
          <input v-model="nome" type="text" maxlength="120" required />
        </label>

        <label class="campo">
          <span>Descrição</span>
          <textarea v-model="descricao" rows="3" maxlength="2000"></textarea>
        </label>

        <label class="campo campo-curto">
          <span>Prazo padrão de empréstimo (dias) *</span>
          <input v-model.number="prazoDias" type="number" min="1" max="90" required />
        </label>

        <p v-if="erro" class="mensagem-erro">{{ erro }}</p>
        <p v-if="sucesso" class="mensagem-sucesso">{{ sucesso }}</p>

        <div class="acoes-form">
          <button type="submit" :disabled="salvando">
            {{ salvando ? 'Salvando…' : store.biblioteca ? 'Salvar alterações' : 'Criar biblioteca' }}
          </button>
          <RouterLink v-if="store.biblioteca" to="/minha-biblioteca/livros">
            Gerenciar livros
          </RouterLink>
        </div>
      </form>

      <p v-if="store.biblioteca" class="rodape">
        Biblioteca criada em
        {{ new Date(store.biblioteca.criadoEm).toLocaleDateString('pt-BR') }}.
      </p>
    </template>
  </section>
</template>

<style scoped>
.introducao {
  color: #52606d;
}

.campo-curto {
  max-width: 220px;
}

.rodape {
  margin-top: 1rem;
  color: #6b7280;
  font-size: 0.9rem;
}
</style>
