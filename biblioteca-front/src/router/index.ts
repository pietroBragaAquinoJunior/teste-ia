import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'catalogo',
      component: () => import('@/views/HomeView.vue'),
    },
    {
      path: '/livros/:id',
      name: 'livro-detalhe',
      component: () => import('@/views/LivroDetalheView.vue'),
    },
    {
      path: '/bibliotecas',
      name: 'bibliotecas',
      component: () => import('@/views/BibliotecasView.vue'),
    },
    {
      path: '/bibliotecas/:id',
      name: 'biblioteca',
      component: () => import('@/views/BibliotecaView.vue'),
    },
    {
      path: '/minha-biblioteca',
      name: 'minha-biblioteca',
      component: () => import('@/views/MinhaBibliotecaView.vue'),
      meta: { requerLogin: true },
    },
    {
      path: '/minha-biblioteca/livros',
      name: 'meus-livros',
      component: () => import('@/views/MeusLivrosView.vue'),
      meta: { requerLogin: true },
    },
    {
      path: '/minha-biblioteca/livros/novo',
      name: 'livro-novo',
      component: () => import('@/views/LivroFormView.vue'),
      meta: { requerLogin: true },
    },
    {
      path: '/minha-biblioteca/livros/:id/editar',
      name: 'livro-editar',
      component: () => import('@/views/LivroFormView.vue'),
      meta: { requerLogin: true },
    },
    {
      path: '/minha-biblioteca/emprestimos',
      name: 'emprestimos-recebidos',
      component: () => import('@/views/EmprestimosRecebidosView.vue'),
      meta: { requerLogin: true },
    },
    {
      path: '/meus-emprestimos',
      name: 'meus-emprestimos',
      component: () => import('@/views/MeusEmprestimosView.vue'),
      meta: { requerLogin: true },
    },
    {
      path: '/callback',
      name: 'callback',
      component: () => import('@/views/CallbackView.vue'),
    },
    {
      path: '/silent-callback',
      name: 'silent-callback',
      component: () => import('@/views/SilentCallbackView.vue'),
    },
    {
      path: '/perfil',
      name: 'perfil',
      component: () => import('@/views/PerfilView.vue'),
      meta: { requerLogin: true },
    },
  ],
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()

  if (to.meta.requerLogin && !auth.autenticado) {
    await auth.login(to.fullPath)
    return false
  }

  return true
})

export default router
