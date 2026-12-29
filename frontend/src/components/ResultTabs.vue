<script setup lang="ts">
import { computed } from 'vue'
import { artifactUrl } from '../api/client'
import type { CompilationResult, Diagnostic, TabKey } from '../types'
import { formatBytes } from '../utils/download'
import CallGraphPanel from './CallGraphPanel.vue'
import CfgPanel from './CfgPanel.vue'
import DiagnosticsPanel from './DiagnosticsPanel.vue'
import SemanticsPanel from './SemanticsPanel.vue'
import TextView from './TextView.vue'
import TokenTable from './TokenTable.vue'

const props = defineProps<{
  result: CompilationResult | null
  busy: boolean
  active: TabKey
}>()

const emit = defineEmits<{
  (e: 'update:active', tab: TabKey): void
  (e: 'select-diagnostic', d: Diagnostic): void
}>()

const TABS: { key: TabKey; label: string }[] = [
  { key: 'diagnostics', label: '诊断' },
  { key: 'tokens', label: 'Token' },
  { key: 'tree', label: '语法树' },
  { key: 'semantics', label: '语义' },
  { key: 'ir', label: 'LLVM IR' },
  { key: 'cfg', label: '控制流图 CFG' },
  { key: 'callgraph', label: '调用图' },
  { key: 'asm', label: 'RISC-V 汇编' },
]

const errorCount = computed(() => props.result?.diagnostics.filter((d) => d.severity === 'error').length ?? 0)
const warnCount = computed(() => props.result?.diagnostics.filter((d) => d.severity === 'warning').length ?? 0)

const PHASE_LABEL: Record<string, string> = {
  lex: '词法分析',
  syntax: '语法分析',
  semantic: '语义分析',
  ir: '中间代码生成',
  target: '目标代码生成',
  system: '系统',
}

const downloads = computed(() => props.result?.artifacts ?? [])

function badge(key: TabKey): string {
  const r = props.result
  if (!r) return ''
  switch (key) {
    case 'diagnostics':
      return String(r.diagnostics.length)
    case 'tokens':
      return r.tokens.length ? String(r.tokens.length) : ''
    case 'cfg':
      return r.functions.length ? String(r.functions.length) : ''
    default:
      return ''
  }
}

function onKey(ev: KeyboardEvent, idx: number): void {
  const n = TABS.length
  let next = idx
  if (ev.key === 'ArrowRight') next = (idx + 1) % n
  else if (ev.key === 'ArrowLeft') next = (idx - 1 + n) % n
  else return
  ev.preventDefault()
  emit('update:active', TABS[next].key)
  ;(ev.currentTarget as HTMLElement).parentElement?.querySelectorAll<HTMLElement>('[role=tab]')[next]?.focus()
}
</script>

<template>
  <section class="result">
    <div class="summary" v-if="result">
      <span v-if="result.success" class="tag ok-tag">编译成功</span>
      <span v-else class="tag error">编译失败：{{ PHASE_LABEL[result.phase] ?? result.phase }}</span>
      <span class="muted">
        {{ errorCount }} 个错误，{{ warnCount }} 个警告，耗时 {{ result.durationMs }} ms
      </span>
    </div>
    <div class="summary muted" v-else>点击「编译」查看各阶段结果</div>

    <div class="tabs" role="tablist" aria-label="编译结果">
      <button
        v-for="(t, i) in TABS"
        :key="t.key"
        type="button"
        role="tab"
        class="tab"
        :class="{ active: active === t.key, danger: t.key === 'diagnostics' && errorCount > 0 }"
        :aria-selected="active === t.key"
        :tabindex="active === t.key ? 0 : -1"
        @click="emit('update:active', t.key)"
        @keydown="onKey($event, i)"
      >
        {{ t.label }}<span v-if="badge(t.key)" class="badge" :class="{ error: t.key === 'diagnostics' && errorCount > 0 }">{{ badge(t.key) }}</span>
      </button>
    </div>

    <div class="panel" role="tabpanel">
      <div v-if="busy" class="loading" aria-live="polite">正在编译…</div>
      <div v-if="!result && !busy" class="empty">还没有编译结果</div>
      <template v-else-if="result">
        <div v-show="active === 'diagnostics'" class="scroll"><DiagnosticsPanel :diagnostics="result.diagnostics" @select="emit('select-diagnostic', $event)" /></div>
        <div v-show="active === 'tokens'" class="scroll"><TokenTable :tokens="result.tokens" /></div>
        <div v-show="active === 'tree'" class="fill"><TextView :text="result.parseTreeIndented ?? result.parseTree" filename="tree.txt" empty="暂无语法树（语法分析未完成）" :line-numbers="false" /></div>
        <div v-show="active === 'semantics'" class="scroll"><SemanticsPanel :semantics="result.semantics" /></div>
        <div v-show="active === 'ir'" class="fill"><TextView :text="result.ir" filename="out.ll" empty="暂无 LLVM IR（需先通过语义分析）" /></div>
        <div v-show="active === 'cfg'" class="fill"><CfgPanel v-if="active === 'cfg'" :functions="result.functions" /></div>
        <div v-show="active === 'callgraph'" class="fill"><CallGraphPanel v-if="active === 'callgraph'" :dot="result.callGraphDot" /></div>
        <div v-show="active === 'asm'" class="fill"><TextView :text="result.assembly" filename="out.s" empty="暂无汇编（需先生成合法的 LLVM IR）" /></div>
      </template>
    </div>

    <footer v-if="downloads.length" class="downloads">
      <span class="muted">产物：</span>
      <a v-for="a in downloads" :key="a.name" :href="artifactUrl(result!.id, a.name)" :download="a.name.replace('/', '_')">
        {{ a.name }} <small>{{ formatBytes(a.size) }}</small>
      </a>
    </footer>
  </section>
</template>

<style scoped>
.result { display: flex; flex-direction: column; height: 100%; min-height: 0; background: var(--panel); }
.summary { display: flex; align-items: center; gap: 10px; padding: 8px 12px; border-bottom: 1px solid var(--border); min-height: 40px; }
.muted { color: var(--muted); font-size: 13px; }
.ok-tag { background: #dcfce7; color: #166534; }
.tabs { display: flex; flex-wrap: wrap; gap: 2px; padding: 0 8px; border-bottom: 1px solid var(--border); background: #fafbfd; }
.tab { border: none; border-bottom: 2px solid transparent; border-radius: 0; padding: 8px 12px; background: transparent; }
.tab:hover:not(:disabled) { color: var(--primary); }
.tab.active { border-bottom-color: var(--primary); color: var(--primary); font-weight: 600; }
.tab.danger:not(.active) { color: var(--danger); }
.tab .badge { margin-left: 6px; }
.panel { position: relative; flex: 1; min-height: 0; display: flex; flex-direction: column; }
.panel > .scroll { flex: 1; min-height: 0; overflow: auto; }
.panel > .fill { flex: 1; min-height: 0; display: flex; flex-direction: column; }
.panel > .fill > * { flex: 1; min-height: 0; }
.panel > [style*='display: none'] { flex: 0 0 0; }
.loading {
  position: absolute;
  inset: 0;
  z-index: 5;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.75);
  color: var(--primary);
  font-weight: 600;
}
.downloads { display: flex; flex-wrap: wrap; gap: 6px 14px; align-items: center; padding: 6px 12px; border-top: 1px solid var(--border); font-size: 12px; background: #fafbfd; }
.downloads a { color: var(--primary); text-decoration: none; font-family: var(--mono); }
.downloads a:hover { text-decoration: underline; }
.downloads small { color: var(--muted); }
</style>
