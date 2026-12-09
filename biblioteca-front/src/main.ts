import { createApp } from 'vue'
import { createPinia } from 'pinia'

import App from './App.vue'
import router from './router'
import { useAuthStore } from './stores/auth'

async function iniciar() {
  const app = createApp(App)

  app.use(createPinia())

  const auth = useAuthStore()
  await auth.carregar()
  auth.observar()

  app.use(router)
  app.mount('#app')
}

void iniciar()
