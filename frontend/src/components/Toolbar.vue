<script setup lang="ts">
import type { ExampleItem } from '../types'

defineProps<{
  examples: ExampleItem[]
  busy: boolean
  canDownload: boolean
  exampleId: string
}>()

const emit = defineEmits<{
  (e: 'compile'): void
  (e: 'example', id: string): void
  (e: 'clear'): void
  (e: 'download-all'): void
}>()

function onExample(ev: Event): void {
  const id = (ev.target as HTMLSelectElement).value
  if (id) emit('example', id)
}
</script>

<template>
  <header class="toolbar">
    <h1>CymbolSimple 在线编译器</h1>
    <div class="actions">
      <button type="button" class="primary" :disabled="busy" @click="emit('compile')" title="Ctrl + Enter">
        {{ busy ? '编译中…' : '▶ 编译' }}
      </button>
      <label class="sr-only" for="example-select">示例</label>
      <select id="example-select" :value="exampleId" :disabled="busy || examples.length === 0" @change="onExample">
        <option value="" disabled>{{ examples.length ? '载入示例…' : '示例加载中…' }}</option>
        <option v-for="ex in examples" :key="ex.id" :value="ex.id">{{ ex.title }}</option>
      </select>
      <button type="button" :disabled="busy" @click="emit('clear')">清空</button>
      <button type="button" :disabled="busy || !canDownload" @click="emit('download-all')">下载全部产物 (ZIP)</button>
    </div>
    <span class="hint">Ctrl + Enter 编译</span>
  </header>
</template>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 8px 16px;
  background: #fff;
  border-bottom: 1px solid var(--border);
  flex-wrap: wrap;
}
h1 { margin: 0; font-size: 17px; font-weight: 700; color: #111827; }
.actions { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.hint { color: var(--muted); font-size: 12px; margin-left: auto; }
.sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  overflow: hidden;
  clip: rect(0 0 0 0);
  white-space: nowrap;
}
@media (max-width: 560px) {
  .hint { display: none; }
}
</style>
