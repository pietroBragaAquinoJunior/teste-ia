const TIPOS_ACEITOS = ['image/jpeg', 'image/png', 'image/webp']
const CAPA_MAX_BYTES = 2 * 1024 * 1024

export interface CapaProcessada {
  base64: string
  mime: string
  preview: string
}

export async function processarCapa(arquivo: File): Promise<CapaProcessada> {
  if (!TIPOS_ACEITOS.includes(arquivo.type)) {
    throw new Error('Escolha uma imagem JPEG, PNG ou WebP.')
  }

  const imagem = await carregarImagem(arquivo)
  let ladoMaximo = 1000
  let qualidade = 0.82

  for (let tentativa = 0; tentativa < 5; tentativa += 1) {
    const dataUrl = desenhar(imagem, ladoMaximo, qualidade)
    const separador = dataUrl.indexOf(',')
    const cabecalho = dataUrl.slice(0, separador)
    const base64 = dataUrl.slice(separador + 1)
    const mime = /data:([^;]+)/.exec(cabecalho)?.[1] ?? 'image/webp'
    const bytes = Math.ceil((base64.length * 3) / 4)

    if (bytes <= CAPA_MAX_BYTES) {
      return { base64, mime, preview: dataUrl }
    }

    ladoMaximo = Math.round(ladoMaximo * 0.75)
    qualidade = Math.max(0.5, qualidade - 0.1)
  }

  throw new Error('Não foi possível reduzir a capa para menos de 2 MB.')
}

export function capaParaPreview(base64: string | null, mime: string | null): string | null {
  if (!base64 || !mime) {
    return null
  }
  return `data:${mime};base64,${base64}`
}

function carregarImagem(arquivo: File): Promise<HTMLImageElement> {
  return new Promise((resolve, reject) => {
    const url = URL.createObjectURL(arquivo)
    const imagem = new Image()
    imagem.onload = () => {
      URL.revokeObjectURL(url)
      resolve(imagem)
    }
    imagem.onerror = () => {
      URL.revokeObjectURL(url)
      reject(new Error('Não foi possível ler a imagem.'))
    }
    imagem.src = url
  })
}

function desenhar(imagem: HTMLImageElement, ladoMaximo: number, qualidade: number): string {
  const maiorLado = Math.max(imagem.naturalWidth, imagem.naturalHeight)
  const escala = Math.min(1, ladoMaximo / maiorLado)
  const largura = Math.max(1, Math.round(imagem.naturalWidth * escala))
  const altura = Math.max(1, Math.round(imagem.naturalHeight * escala))

  const canvas = document.createElement('canvas')
  canvas.width = largura
  canvas.height = altura

  const contexto = canvas.getContext('2d')
  if (!contexto) {
    throw new Error('Seu navegador não conseguiu processar a imagem.')
  }

  contexto.fillStyle = '#ffffff'
  contexto.fillRect(0, 0, largura, altura)
  contexto.drawImage(imagem, 0, 0, largura, altura)

  return canvas.toDataURL('image/webp', qualidade)
}
