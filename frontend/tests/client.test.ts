import { afterEach, describe, expect, it, vi } from 'vitest'
import {
  ApiError,
  artifactUrl,
  compile,
  fetchExamples,
  fetchMeta,
  zipUrl,
} from '../src/api/client'
import type { CompilationResult, ExampleItem, MetaInfo } from '../src/types'

const RESULT: CompilationResult = {
  id: '20261216-abcdef123456',
  success: true,
  phase: 'done',
  durationMs: 42,
  sourceName: 'source.txt',
  diagnostics: [],
  tokens: [],
  parseTree: null,
  parseTreeIndented: null,
  semantics: null,
  ir: 'define i32 @main() { ret i32 0 }',
  assembly: null,
  callGraphDot: null,
  functions: [],
  artifacts: [],
}

function jsonResponse(body: unknown, status = 200): Response {
  const payload = typeof body === 'string' ? body : JSON.stringify(body)
  return {
    ok: status >= 200 && status < 300,
    status,
    text: async () => payload,
  } as unknown as Response
}

type FetchMock = ReturnType<typeof vi.fn<(input: RequestInfo | URL, init?: RequestInit) => Promise<Response>>>

function stubFetch(impl: (input: RequestInfo | URL, init?: RequestInit) => Promise<Response>): FetchMock {
  const mock = vi.fn(impl)
  vi.stubGlobal('fetch', mock)
  return mock
}

afterEach(() => {
  vi.unstubAllGlobals()
  vi.clearAllMocks()
})

describe('产物下载地址', () => {
  it('保留 cfg 路径斜杠并逐段编码', () => {
    expect(artifactUrl('a b', 'cfg/main.dot')).toBe(
      '/api/v1/compilations/a%20b/artifacts/cfg/main.dot',
    )
  })

  it('ZIP 地址编码编译编号', () => {
    expect(zipUrl('20261216-abcdef123456')).toBe(
      '/api/v1/compilations/20261216-abcdef123456/artifacts.zip',
    )
  })
})

describe('compile', () => {
  it('发送 POST JSON 并返回类型化结果', async () => {
    const mock = stubFetch(async () => jsonResponse(RESULT))

    const data = await compile({ source: 'int main(){ return 0; }' })

    expect(data).toEqual(RESULT)
    const firstCall = mock.mock.calls[0]
    expect(firstCall?.[0]).toBe('/api/v1/compilations')
    const init = firstCall?.[1] as RequestInit
    expect(init.method).toBe('POST')
    expect(JSON.parse(String(init.body))).toEqual({ source: 'int main(){ return 0; }' })
  })

  it('把后端结构化错误映射为 ApiError', async () => {
    stubFetch(async () =>
      jsonResponse(
        {
          success: false,
          error: { code: 'INVALID_INPUT', message: '请求参数不合法', detail: 'source: 不能为空' },
        },
        422,
      ),
    )

    const err = await compile({ source: '' }).catch((e: unknown) => e)
    expect(err).toBeInstanceOf(ApiError)
    expect(err).toMatchObject({
      name: 'ApiError',
      code: 'INVALID_INPUT',
      status: 422,
      detail: 'source: 不能为空',
    })
    expect((err as Error).message).toBe('请求参数不合法')
  })

  it('网络失败映射为 NETWORK 可读错误', async () => {
    stubFetch(async () => {
      throw new TypeError('Failed to fetch')
    })

    await expect(compile({ source: 'int main(){ return 0; }' })).rejects.toMatchObject({
      code: 'NETWORK',
    })
  })

  it('结果结构不合法时拒绝强转', async () => {
    stubFetch(async () => jsonResponse({ hello: 'world' }))
    await expect(compile({ source: 'int main(){ return 0; }' })).rejects.toMatchObject({
      code: 'BAD_RESPONSE',
    })
  })
})

describe('fetchExamples / fetchMeta', () => {
  it('过滤示例列表中的非法条目', async () => {
    const good: ExampleItem = { id: '01-constant', title: '常数', source: 'int main(){ 9; }' }
    const second: ExampleItem = { id: '06-if', title: '分支', source: 'int main(){ if (1) { return 1; } }' }
    stubFetch(async () => jsonResponse([good, { id: 2, title: 'bad' }, null, second]))

    await expect(fetchExamples()).resolves.toEqual([good, second])
  })

  it('元信息缺少上限字段时报错', async () => {
    stubFetch(async () => jsonResponse({ backendVersion: '1.0.0' }))
    await expect(fetchMeta()).rejects.toMatchObject({ code: 'BAD_RESPONSE' })
  })

  it('元信息合法时返回上限参数', async () => {
    const payload: MetaInfo = {
      backendVersion: '1.0.0',
      core: 'Java + ANTLR 4.13.2 + LLVM 13',
      maxSourceBytes: 4096,
      compileTimeoutSec: 20,
      maxConcurrency: 2,
    }
    stubFetch(async () => jsonResponse(payload))
    await expect(fetchMeta()).resolves.toEqual(payload)
  })
})
