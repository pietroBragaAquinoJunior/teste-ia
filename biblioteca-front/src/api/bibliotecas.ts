import { apiUrl } from '@/auth/oidc'
import { apiFetch } from './client'
import type { Biblioteca, BibliotecaRequest, Livro, LivroRequest, LivroResumo } from './types'

export interface FiltrosLivro {
  q?: string
  genero?: string
  disponivel?: boolean | null
}

export const bibliotecasApi = {
  listar(q?: string): Promise<Biblioteca[]> {
    const params = new URLSearchParams()
    if (q) {
      params.set('q', q)
    }
    const consulta = params.toString()
    return apiFetch<Biblioteca[]>(`/api/bibliotecas${consulta ? `?${consulta}` : ''}`)
  },

  minha(): Promise<Biblioteca> {
    return apiFetch<Biblioteca>('/api/bibliotecas/minha')
  },

  obter(id: string): Promise<Biblioteca> {
    return apiFetch<Biblioteca>(`/api/bibliotecas/${id}`)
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

  livros(id: string, filtros: FiltrosLivro = {}): Promise<LivroResumo[]> {
    return apiFetch<LivroResumo[]>(`/api/bibliotecas/${id}/livros${queryDeFiltros(filtros)}`)
  },
}

export const livrosApi = {
  buscar(filtros: FiltrosLivro & { bibliotecaId?: string } = {}): Promise<LivroResumo[]> {
    const params = new URLSearchParams()
    if (filtros.q) {
      params.set('q', filtros.q)
    }
    if (filtros.bibliotecaId) {
      params.set('bibliotecaId', filtros.bibliotecaId)
    }
    if (filtros.genero) {
      params.set('genero', filtros.genero)
    }
    if (filtros.disponivel !== undefined && filtros.disponivel !== null) {
      params.set('disponivel', String(filtros.disponivel))
    }
    const consulta = params.toString()
    return apiFetch<LivroResumo[]>(`/api/livros${consulta ? `?${consulta}` : ''}`)
  },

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

  solicitar(id: string): Promise<unknown> {
    return apiFetch<unknown>(`/api/livros/${id}/emprestimos`, { method: 'POST' })
  },
}

export function capaUrl(livroId: string): string {
  return `${apiUrl}/api/livros/${livroId}/capa`
}

function queryDeFiltros(filtros: FiltrosLivro): string {
  const params = new URLSearchParams()
  if (filtros.q) {
    params.set('q', filtros.q)
  }
  if (filtros.genero) {
    params.set('genero', filtros.genero)
  }
  if (filtros.disponivel !== undefined && filtros.disponivel !== null) {
    params.set('disponivel', String(filtros.disponivel))
  }
  const consulta = params.toString()
  return consulta ? `?${consulta}` : ''
}
