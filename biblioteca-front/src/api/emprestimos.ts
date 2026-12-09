import { apiFetch } from './client'
import type { Emprestimo } from './types'

export const emprestimosApi = {
  meus(): Promise<Emprestimo[]> {
    return apiFetch<Emprestimo[]>('/api/emprestimos/me')
  },

  solicitacoesRecebidas(): Promise<Emprestimo[]> {
    return apiFetch<Emprestimo[]>('/api/bibliotecas/minha/solicitacoes')
  },

  recebidos(): Promise<Emprestimo[]> {
    return apiFetch<Emprestimo[]>('/api/bibliotecas/minha/emprestimos')
  },

  aprovar(id: string): Promise<Emprestimo> {
    return apiFetch<Emprestimo>(`/api/emprestimos/${id}/aprovacao`, { method: 'POST' })
  },

  recusar(id: string): Promise<Emprestimo> {
    return apiFetch<Emprestimo>(`/api/emprestimos/${id}/recusa`, { method: 'POST' })
  },

  cancelar(id: string): Promise<Emprestimo> {
    return apiFetch<Emprestimo>(`/api/emprestimos/${id}/cancelamento`, { method: 'POST' })
  },

  renovar(id: string): Promise<Emprestimo> {
    return apiFetch<Emprestimo>(`/api/emprestimos/${id}/renovacao`, { method: 'POST' })
  },

  devolver(id: string): Promise<Emprestimo> {
    return apiFetch<Emprestimo>(`/api/emprestimos/${id}/devolucao`, { method: 'POST' })
  },
}
