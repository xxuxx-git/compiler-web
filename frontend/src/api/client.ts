import type {
  ApiErrorBody,
  CompilationResult,
  CompileRequest,
  ExampleItem,
  MetaInfo,
} from '../types'

const BASE: string = import.meta.env.VITE_API_BASE ?? ''
const API = `${BASE}/api/v1`

export class ApiError extends Error {
  constructor(
    public readonly code: string,
    message: string,
    public readonly status: number = 0,
    public readonly detail?: string,
  ) {
    super(message)
    this.name = 'ApiError'
  }
}

function isRecord(v: unknown): v is Record<string, unknown> {
  return typeof v === 'object' && v !== null
}

function isErrorBody(v: unknown): v is { error: ApiErrorBody } {
  if (!isRecord(v) || !isRecord(v.error)) return false
  return typeof v.error.code === 'string' && typeof v.error.message === 'string'
}

function isCompilationResult(v: unknown): v is CompilationResult {
  return (
    isRecord(v) &&
    typeof v.id === 'string' &&
    typeof v.success === 'boolean' &&
    typeof v.phase === 'string' &&
    Array.isArray(v.diagnostics)
  )
}

async function request(path: string, init?: RequestInit, timeoutMs = 45_000): Promise<unknown> {
  const ctrl = new AbortController()
  const timer = setTimeout(() => ctrl.abort(), timeoutMs)
  let res: Response
  try {
    res = await fetch(`${API}${path}`, { ...init, signal: ctrl.signal })
  } catch (e) {
    if (e instanceof DOMException && e.name === 'AbortError') {
      throw new ApiError('CLIENT_TIMEOUT', '请求超时，请稍后重试')
    }
    throw new ApiError('NETWORK', '无法连接后端服务，请确认服务已启动且网络正常')
  } finally {
    clearTimeout(timer)
  }

  const text = await res.text()
  let body: unknown = null
  if (text) {
    try {
      body = JSON.parse(text)
    } catch {
      body = null
    }
  }

  if (!res.ok) {
    if (isErrorBody(body)) {
      throw new ApiError(body.error.code, body.error.message, res.status, body.error.detail ?? undefined)
    }
    throw new ApiError('HTTP_ERROR', `服务返回异常（HTTP ${res.status}）`, res.status)
  }
  if (body === null) throw new ApiError('BAD_RESPONSE', '服务返回了无法解析的内容', res.status)
  return body
}

export async function compile(req: CompileRequest): Promise<CompilationResult> {
  const body = await request('/compilations', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(req),
  })
  if (!isCompilationResult(body)) throw new ApiError('BAD_RESPONSE', '编译结果格式不正确')
  return body
}

export async function fetchExamples(): Promise<ExampleItem[]> {
  const body = await request('/examples')
  if (!Array.isArray(body)) throw new ApiError('BAD_RESPONSE', '示例列表格式不正确')
  return body.filter(
    (x): x is ExampleItem =>
      isRecord(x) && typeof x.id === 'string' && typeof x.title === 'string' && typeof x.source === 'string',
  )
}

export async function fetchMeta(): Promise<MetaInfo> {
  const body = await request('/meta')
  if (!isRecord(body) || typeof body.maxSourceBytes !== 'number') {
    throw new ApiError('BAD_RESPONSE', '元信息格式不正确')
  }
  return body as unknown as MetaInfo
}

/** 产物下载地址：路径逐段编码，cfg/<fn>.dot 的斜杠保留。 */
export function artifactUrl(id: string, name: string): string {
  const path = name.split('/').map(encodeURIComponent).join('/')
  return `${API}/compilations/${encodeURIComponent(id)}/artifacts/${path}`
}

export function zipUrl(id: string): string {
  return `${API}/compilations/${encodeURIComponent(id)}/artifacts.zip`
}
