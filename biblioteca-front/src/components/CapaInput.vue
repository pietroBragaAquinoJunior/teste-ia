<script setup lang="ts">
import { computed, ref } from 'vue'
import { processarCapa } from '@/utils/capa'

interface Capa {
  base64: string
  mime: string
}

const capa = defineModel<Capa | null>({ default: null })

const erro = ref('')
const processando = ref(false)
const inputArquivo = ref<HTMLInputElement | null>(null)

const preview = computed(() =>
  capa.value ? `data:${capa.value.mime};base64,${capa.value.base64}` : null,
)

async function selecionar(event: Event) {
  const alvo = event.target as HTMLInputElement
  const arquivo = alvo.files?.[0]
  if (!arquivo) {
    return
  }

  erro.value = ''
  processando.value = true
  try {
    const processada = await processarCapa(arquivo)
    capa.value = { base64: processada.base64, mime: processada.mime }
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível processar a imagem.'
  } finally {
    processando.value = false
    alvo.value = ''
  }
}

function remover() {
  capa.value = null
  erro.value = ''
}
</script>

<template>
  <div class="capa-campo">
    <span class="rotulo">Capa (opcional)</span>

    <div class="capa-conteudo">
      <img v-if="preview" :src="preview" alt="Prévia da capa" class="capa-preview" />
      <div v-else class="capa-vazia">Sem capa</div>

      <div class="capa-acoes">
        <input
          ref="inputArquivo"
          class="oculto"
          type="file"
          accept="image/jpeg,image/png,image/webp"
          @change="selecionar"
        />
        <button type="button" class="secundario" :disabled="processando" @click="inputArquivo?.click()">
          {{ processando ? 'Processando…' : preview ? 'Trocar imagem' : 'Escolher imagem' }}
        </button>
        <button v-if="preview" type="button" class="secundario" @click="remover">
          Remover capa
        </button>
        <small>JPEG, PNG ou WebP. A imagem é redimensionada automaticamente até 2 MB.</small>
      </div>
    </div>

    <p v-if="erro" class="mensagem-erro">{{ erro }}</p>
  </div>
</template>

<style scoped>
.capa-campo {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.rotulo {
  font-weight: 600;
}

.capa-conteudo {
  display: flex;
  gap: 1rem;
  align-items: flex-start;
}

.capa-preview,
.capa-vazia {
  width: 110px;
  height: 155px;
  border-radius: 0.5rem;
  border: 1px dashed #c7beb0;
  background: #f3efe8;
  object-fit: cover;
  flex: 0 0 auto;
}

.capa-vazia {
  display: grid;
  place-items: center;
  color: #7b6f61;
  font-size: 0.75rem;
}

.capa-acoes {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 0.5rem;
}

.capa-acoes small {
  color: #6b7280;
}

.oculto {
  display: none;
}
</style>
