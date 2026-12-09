import { apiFetch } from './client'
import type { Biblioteca, BibliotecaRequest, Livro, LivroRequest, LivroResumo } from './types'

export const bibliotecasApi = {
  minha(): Promise<Biblioteca> {
    return apiFetch<Biblioteca>('/api/bibliotecas/minha')
  },

  criar(dados: BibliotecaRequest): Promise<Biblioteca> {
    return apiFetch<Biblioteca>('/api/bibliotecas', {
      method: 'POST',
      body: JSON.stringify(dados),
    })
  },

  atualizar(id: string, dados: BibliotecaRequest): Promise<Biblioteca> {
    return apiFetch<Biblioteca>(`/api/bibliotecas/${id}`, {
      method: 'PUT',
      body: JSON.stringify(dados),
    })
  },

  livros(id: string): Promise<LivroResumo[]> {
    return apiFetch<LivroResumo[]>(`/api/bibliotecas/${id}/livros`)
  },
}

export const livrosApi = {
  obter(id: string): Promise<Livro> {
    return apiFetch<Livro>(`/api/livros/${id}`)
  },

  criar(bibliotecaId: string, dados: LivroRequest): Promise<Livro> {
    return apiFetch<Livro>(`/api/bibliotecas/${bibliotecaId}/livros`, {
      method: 'POST',
      body: JSON.stringify(dados),
    })
  },

  atualizar(id: string, dados: LivroRequest): Promise<Livro> {
    return apiFetch<Livro>(`/api/livros/${id}`, {
      method: 'PUT',
      body: JSON.stringify(dados),
    })
  },

  alterarDisponibilidade(id: string, disponivel: boolean): Promise<Livro> {
    return apiFetch<Livro>(`/api/livros/${id}/disponibilidade`, {
      method: 'PATCH',
      body: JSON.stringify({ disponivel }),
    })
  },

  excluir(id: string): Promise<void> {
    return apiFetch<void>(`/api/livros/${id}`, { method: 'DELETE' })
  },
}
