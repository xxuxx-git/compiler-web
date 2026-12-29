<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ApiError, compile, fetchExamples, fetchMeta, zipUrl } from './api/client'
import ResultTabs from './components/ResultTabs.vue'
import SourceEditor from './components/SourceEditor.vue'
import Toolbar from './components/Toolbar.vue'
import type { CompilationResult, Diagnostic, ExampleItem, MetaInfo, TabKey } from './types'

const DEFAULT_SOURCE = `// CymbolSimple 示例：按 Ctrl+Enter 编译
int add(int x, int y) {
    return x + y;
}

int main() {
    int a = 3;
    int b = a * (2 + 4);
    return add(a, b);
}
`

const source = ref(DEFAULT_SOURCE)
const result = ref<CompilationResult | null>(null)
const diagnostics = ref<Diagnostic[]>([])
const busy = ref(false)
const errorMessage = ref('')
const examples = ref<ExampleItem[]>([])
const exampleId = ref('')
const meta = ref<MetaInfo | null>(null)
const activeTab = ref<TabKey>('diagnostics')
const editor = ref<InstanceType<typeof SourceEditor> | null>(null)

const encoder = new TextEncoder()

onMounted(async () => {
  const [ex, m] = await Promise.allSettled([fetchExamples(), fetchMeta()])
  if (ex.status === 'fulfilled') examples.value = ex.value
  else errorMessage.value = describe(ex.reason)
  if (m.status === 'fulfilled') meta.value = m.value
})

function describe(e: unknown): string {
  if (e instanceof ApiError) return e.detail ? `${e.message}（${e.detail}）` : e.message
  return '发生未知错误，请稍后重试'
}

/**
 * 编译完成后选择要展示的页：失败时看诊断；成功时若停在诊断页且没有警告就跳到 IR，
 * 有警告则留在诊断页让用户看到；用户已手动切到其他页则保持不动。
 */
function pickTab(r: CompilationResult): TabKey {
  if (!r.success) return 'diagnostics'
  if (activeTab.value !== 'diagnostics') return activeTab.value
  return r.diagnostics.length > 0 ? 'diagnostics' : 'ir'
}

async function runCompile(): Promise<void> {
  if (busy.value) return
  errorMessage.value = ''

  if (!source.value.trim()) {
    errorMessage.value = '源码为空，请先输入代码或载入示例'
    return
  }
  const limit = meta.value?.maxSourceBytes
  if (limit && encoder.encode(source.value).length > limit) {
    errorMessage.value = `源码超过上限 ${limit} 字节，请精简后再编译`
    return
  }

  busy.value = true
  try {
    const r = await compile({ source: source.value })
    result.value = r
    diagnostics.value = r.diagnostics
    activeTab.value = pickTab(r)
  } catch (e) {
    errorMessage.value = describe(e)
  } finally {
    busy.value = false
  }
}

function loadExample(id: string): void {
  const ex = examples.value.find((x) => x.id === id)
  if (!ex) return
  exampleId.value = id
  source.value = ex.source
  result.value = null
  diagnostics.value = []
  errorMessage.value = ''
  activeTab.value = 'diagnostics'
}

function clearAll(): void {
  source.value = ''
  result.value = null
  diagnostics.value = []
  exampleId.value = ''
  errorMessage.value = ''
  activeTab.value = 'diagnostics'
}

function downloadAll(): void {
  if (!result.value) return
  window.location.assign(zipUrl(result.value.id))
}

function locate(d: Diagnostic): void {
  editor.value?.reveal(d)
}
</script>

<template>
  <div class="app">
    <Toolbar
      :examples="examples"
      :busy="busy"
      :can-download="!!result && result.artifacts.length > 0"
      :example-id="exampleId"
      @compile="runCompile"
      @example="loadExample"
      @clear="clearAll"
      @download-all="downloadAll"
    />

    <div v-if="errorMessage" class="notice error banner" role="alert">
      {{ errorMessage }}
      <button type="button" class="close" aria-label="关闭提示" @click="errorMessage = ''">×</button>
    </div>

    <main class="main">
      <section class="left" aria-label="源码">
        <div class="pane-title">源码<span class="muted"> · CymbolSimple</span></div>
        <div class="editor-wrap">
          <SourceEditor ref="editor" v-model="source" :diagnostics="diagnostics" @compile="runCompile" />
        </div>
      </section>
      <section class="right" aria-label="编译结果">
        <ResultTabs v-model:active="activeTab" :result="result" :busy="busy" @select-diagnostic="locate" />
      </section>
    </main>
  </div>
</template>

<style scoped>
.app { display: flex; flex-direction: column; height: 100%; min-height: 0; }
.banner { display: flex; align-items: center; justify-content: space-between; margin: 8px 16px 0; }
.close { border: none; background: transparent; font-size: 18px; line-height: 1; padding: 0 4px; color: inherit; }
.main { flex: 1; min-height: 0; display: grid; grid-template-columns: minmax(380px, 5fr) minmax(460px, 7fr); gap: 12px; padding: 12px 16px 16px; }
.left, .right { min-height: 0; min-width: 0; display: flex; flex-direction: column; border: 1px solid var(--border); border-radius: 8px; overflow: hidden; background: var(--panel); }
.pane-title { padding: 8px 12px; font-weight: 600; border-bottom: 1px solid var(--border); background: #fafbfd; }
.muted { color: var(--muted); font-weight: 400; }
.editor-wrap { flex: 1; min-height: 0; }

@media (max-width: 1023px) {
  .main { grid-template-columns: 1fr; grid-template-rows: minmax(260px, 1fr) minmax(360px, 1.4fr); overflow: auto; }
}
</style>
