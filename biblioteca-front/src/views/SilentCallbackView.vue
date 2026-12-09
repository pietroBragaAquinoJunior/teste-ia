<script setup lang="ts">
import { onMounted } from 'vue'
import { userManager } from '@/auth/oidc'

onMounted(() => {
  void userManager.signinSilentCallback()
})
</script>

<template>
  <span />
</template>
