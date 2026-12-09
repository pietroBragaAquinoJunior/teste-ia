export type EstadoConservacao = 'NOVO' | 'BOM' | 'REGULAR' | 'DANIFICADO'

export interface Biblioteca {
  id: string
  nome: string
  descricao: string | null
  prazoDias: number
  donoId: string
  donoNome: string
  criadoEm: string
  atualizadoEm: string
}

export interface BibliotecaRequest {
  nome: string
  descricao?: string | null
  prazoDias?: number | null
}

export interface LivroResumo {
  id: string
  bibliotecaId: string
  bibliotecaNome: string
  titulo: string
  autor: string
  genero: string | null
  ano: number | null
  estadoConservacao: EstadoConservacao | null
  disponivel: boolean
  temCapa: boolean
}

export interface Livro extends LivroResumo {
  paginas: number | null
  isbn: string | null
  editora: string | null
  sinopse: string | null
  localizacao: string | null
  capaBase64: string | null
  capaMime: string | null
  criadoEm: string
  atualizadoEm: string
}

export interface LivroRequest {
  titulo: string
  autor: string
  paginas: number | null
  isbn: string | null
  editora: string | null
  ano: number | null
  genero: string | null
  sinopse: string | null
  localizacao: string | null
  estadoConservacao: EstadoConservacao | null
  capaBase64: string | null
  capaMime: string | null
}

export interface ErroDeCampo {
  campo: string
  mensagem: string
}

export interface ProblemDetail {
  type?: string
  title?: string
  status?: number
  detail?: string
  erros?: ErroDeCampo[]
}
