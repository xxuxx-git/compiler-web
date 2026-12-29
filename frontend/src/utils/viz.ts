import type { Viz } from '@viz-js/viz'

let cached: Promise<Viz> | null = null

/** 懒加载 Graphviz WASM；失败时清除缓存，允许下次重试。 */
export function getViz(): Promise<Viz> {
  if (!cached) {
    cached = import('@viz-js/viz')
      .then((m) => m.instance())
      .catch((e: unknown) => {
        cached = null
        throw e
      })
  }
  return cached
}
