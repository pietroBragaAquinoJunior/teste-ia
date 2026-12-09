import { ref } from 'vue'
import { defineStore } from 'pinia'
import { bibliotecasApi } from '@/api/bibliotecas'
import { ApiError } from '@/api/client'
import type { Biblioteca, BibliotecaRequest } from '@/api/types'

export const useBibliotecaStore = defineStore('biblioteca', () => {
  const biblioteca = ref<Biblioteca | null>(null)
  const carregando = ref(false)
  const carregada = ref(false)
  const erro = ref('')

  async function carregar(forcar = false): Promise<Biblioteca | null> {
    if (carregada.value && !forcar) {
      return biblioteca.value
    }

    carregando.value = true
    erro.value = ''
    try {
      biblioteca.value = await bibliotecasApi.minha()
    } catch (e) {
      if (e instanceof ApiError && e.status === 404) {
        biblioteca.value = null
      } else {
        erro.value = e instanceof Error ? e.message : 'Não foi possível carregar sua biblioteca.'
      }
    } finally {
      carregando.value = false
      carregada.value = true
    }

    return biblioteca.value
  }

  async function salvar(dados: BibliotecaRequest): Promise<Biblioteca> {
    const salva = biblioteca.value
      ? await bibliotecasApi.atualizar(biblioteca.value.id, dados)
      : await bibliotecasApi.criar(dados)

    biblioteca.value = salva
    carregada.value = true
    erro.value = ''
    return salva
  }

  function limpar() {
    biblioteca.value = null
    carregada.value = false
    carregando.value = false
    erro.value = ''
  }

  return {
    biblioteca,
    carregando,
    carregada,
    erro,
    carregar,
    salvar,
    limpar,
  }
})
