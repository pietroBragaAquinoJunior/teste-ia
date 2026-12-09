import { apiUrl } from '@/auth/oidc'
import { useAuthStore } from '@/stores/auth'
import type { ProblemDetail } from './types'

export class ApiError extends Error {
  readonly status: number
  readonly problem?: ProblemDetail

  constructor(status: number, mensagem: string, problem?: ProblemDetail) {
    super(mensagem)
    this.name = 'ApiError'
    this.status = status
    this.problem = problem
  }
}

export async function apiFetch<T>(path: string, options: RequestInit = {}): Promise<T> {
  const auth = useAuthStore()
  const token = await auth.token()

  const headers = new Headers(options.headers)
  headers.set('Accept', 'application/json')
  if (options.body !== undefined && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json')
  }
  if (token) {
    headers.set('Authorization', `Bearer ${token}`)
  }

  const response = await fetch(`${apiUrl}${path}`, { ...options, headers })

  if (!response.ok) {
    const texto = await response.text()
    let problem: ProblemDetail | undefined
    try {
      problem = texto ? (JSON.parse(texto) as ProblemDetail) : undefined
    } catch {
      problem = undefined
    }
    const mensagem = problem?.detail ?? problem?.title ?? texto
    throw new ApiError(
      response.status,
      mensagem || `Falha na requisição (${response.status})`,
      problem,
    )
  }

  if (response.status === 204) {
    return undefined as T
  }

  return (await response.json()) as T
}
