import type { StatusEmprestimo } from '@/api/types'

export const rotulosStatus: Record<StatusEmprestimo, string> = {
  SOLICITADO: 'Aguardando aprovação',
  ATIVO: 'Em andamento',
  DEVOLVIDO: 'Devolvido',
  RECUSADO: 'Recusado',
  CANCELADO: 'Cancelado',
}

export function classeStatus(status: StatusEmprestimo): string {
  switch (status) {
    case 'SOLICITADO':
      return 'badge-alerta'
    case 'ATIVO':
      return 'badge-ok'
    case 'DEVOLVIDO':
      return 'badge-neutro'
    case 'RECUSADO':
      return 'badge-erro'
    case 'CANCELADO':
      return 'badge-neutro'
  }
}

export function formatarData(valor: string | null): string {
  if (!valor) {
    return '—'
  }
  const somenteData = /^\d{4}-\d{2}-\d{2}$/.test(valor)
  const data = somenteData ? new Date(`${valor}T00:00:00`) : new Date(valor)
  if (Number.isNaN(data.getTime())) {
    return valor
  }
  return data.toLocaleDateString('pt-BR')
}
