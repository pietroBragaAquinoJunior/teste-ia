<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()
const erro = ref('')

onMounted(async () => {
  try {
    const destino = await auth.concluirLogin()
    await router.replace(destino)
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível concluir o login.'
  }
})
</script>

<template>
  <section>
    <p v-if="!erro">Concluindo login…</p>
    <p v-else>{{ erro }}</p>
  </section>
</template>
