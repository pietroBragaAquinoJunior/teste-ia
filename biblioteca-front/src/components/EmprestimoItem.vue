<script setup lang="ts">
import type { Emprestimo } from '@/api/types'
import { classeStatus, formatarData, rotulosStatus } from '@/utils/emprestimo'

defineProps<{
  emprestimo: Emprestimo
  mostrarLeitor?: boolean
}>()
</script>

<template>
  <article class="emprestimo cartao">
    <div class="conteudo">
      <div class="titulo-linha">
        <div>
          <RouterLink
            class="titulo"
            :to="{ name: 'livro-detalhe', params: { id: emprestimo.livroId } }"
          >
            {{ emprestimo.livroTitulo }}
          </RouterLink>
          <p class="autor">{{ emprestimo.livroAutor }}</p>
        </div>
        <div class="selos">
          <span class="badge" :class="classeStatus(emprestimo.status)">
            {{ rotulosStatus[emprestimo.status] }}
          </span>
          <span v-if="emprestimo.atrasado" class="badge badge-erro">Atrasado</span>
        </div>
      </div>

      <dl class="dados">
        <div>
          <dt>Biblioteca</dt>
          <dd>
            <RouterLink :to="{ name: 'biblioteca', params: { id: emprestimo.bibliotecaId } }">
              {{ emprestimo.bibliotecaNome }}
            </RouterLink>
          </dd>
        </div>
        <div v-if="mostrarLeitor">
          <dt>Leitor</dt>
          <dd>{{ emprestimo.leitorNome }}</dd>
        </div>
        <div>
          <dt>Solicitado em</dt>
          <dd>{{ formatarData(emprestimo.solicitadoEm) }}</dd>
        </div>
        <div v-if="emprestimo.prazoEm">
          <dt>Prazo de devolução</dt>
          <dd>{{ formatarData(emprestimo.prazoEm) }}</dd>
        </div>
        <div v-if="emprestimo.devolvidoEm">
          <dt>Devolvido em</dt>
          <dd>{{ formatarData(emprestimo.devolvidoEm) }}</dd>
        </div>
        <div v-if="emprestimo.aprovadoEm">
          <dt>Aprovado em</dt>
          <dd>{{ formatarData(emprestimo.aprovadoEm) }}</dd>
        </div>
        <div v-if="emprestimo.renovacoes > 0">
          <dt>Renovações</dt>
          <dd>{{ emprestimo.renovacoes }} de 1</dd>
        </div>
      </dl>
    </div>

    <div v-if="$slots.default" class="acoes">
      <slot />
    </div>
  </article>
</template>

<style scoped>
.emprestimo {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-start;
  justify-content: space-between;
  gap: 1rem;
}

.conteudo {
  flex: 1 1 320px;
}

.titulo-linha {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-start;
  justify-content: space-between;
  gap: 0.75rem;
}

.titulo {
  font-weight: 700;
  font-size: 1.05rem;
  color: #1f2933;
  text-decoration: none;
}

.titulo:hover {
  text-decoration: underline;
}

.autor {
  margin: 0.15rem 0 0;
  color: #52606d;
  font-size: 0.9rem;
}

.selos {
  display: flex;
  gap: 0.4rem;
  flex-wrap: wrap;
}

.dados {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 0.5rem 1rem;
  margin: 0.9rem 0 0;
  font-size: 0.88rem;
}

.dados dt {
  color: #6b7280;
}

.dados dd {
  margin: 0.1rem 0 0;
}

.acoes {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  min-width: 150px;
}
</style>
