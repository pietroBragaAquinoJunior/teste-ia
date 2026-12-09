import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import type { User } from 'oidc-client-ts'
import { userManager } from '@/auth/oidc'

interface EstadoRetorno {
  returnTo?: string
}

function texto(valor: unknown): string {
  return typeof valor === 'string' ? valor : ''
}

export const useAuthStore = defineStore('auth', () => {
  const user = ref<User | null>(null)
  const carregando = ref(true)

  const autenticado = computed(() => user.value !== null && !user.value.expired)
  const nome = computed(() => {
    const perfil = user.value?.profile
    return texto(perfil?.name) || texto(perfil?.preferred_username)
  })
  const email = computed(() => texto(user.value?.profile.email))

  async function carregar() {
    user.value = await userManager.getUser()
    carregando.value = false
  }

  function observar() {
    userManager.events.addUserLoaded((novo) => {
      user.value = novo
    })
    userManager.events.addUserUnloaded(() => {
      user.value = null
    })
    userManager.events.addAccessTokenExpired(() => {
      user.value = null
    })
  }

  async function login(returnTo = '/') {
    await userManager.signinRedirect({ state: { returnTo } })
  }

  async function concluirLogin() {
    const novo = await userManager.signinRedirectCallback()
    user.value = novo
    const state = novo.state as EstadoRetorno | undefined
    return state?.returnTo ?? '/'
  }

  async function logout() {
    await userManager.signoutRedirect()
  }

  async function token() {
    if (!user.value) {
      user.value = await userManager.getUser()
    }
    return user.value?.access_token ?? null
  }

  return {
    user,
    carregando,
    autenticado,
    nome,
    email,
    carregar,
    observar,
    login,
    concluirLogin,
    logout,
    token,
  }
})
