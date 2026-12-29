<script setup lang="ts">
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { saveText } from '../utils/download'
import { getViz } from '../utils/viz'

const props = defineProps<{
  /** 仅接受服务端返回的 DOT 文本 */
  dot: string
  filename: string
}>()

/** 超过该节点/边数量时不渲染图，直接显示 DOT 原文，避免浏览器卡顿 */
const MAX_ELEMENTS = 200

const host = ref<HTMLDivElement | null>(null)
const status = ref<'idle' | 'loading' | 'ok' | 'fallback'>('idle')
const reason = ref('')
const zoom = ref(1)
let seq = 0

const showSource = computed(() => status.value === 'fallback')

function countElements(dot: string): number {
  return (dot.match(/->/g)?.length ?? 0) + (dot.match(/\[label=/g)?.length ?? 0)
}

/** 只接受 Graphviz 产出的 <svg> 根元素，并移除脚本与事件属性后再挂载。 */
function mountSvg(el: SVGSVGElement): boolean {
  if (!host.value) return false
  el.querySelectorAll('script, foreignObject').forEach((n) => n.remove())
  el.querySelectorAll('*').forEach((n) => {
    for (const attr of Array.from(n.attributes)) {
      if (attr.name.toLowerCase().startsWith('on')) n.removeAttribute(attr.name)
    }
  })
  host.value.replaceChildren(el)
  return true
}

async function render(): Promise<void> {
  const my = ++seq
  zoom.value = 1
  host.value?.replaceChildren()

  if (!props.dot.trim()) {
    status.value = 'idle'
    return
  }
  if (countElements(props.dot) > MAX_ELEMENTS) {
    status.value = 'fallback'
    reason.value = `图过大（超过 ${MAX_ELEMENTS} 个节点/边），已显示 DOT 原文`
    return
  }

  status.value = 'loading'
  try {
    const viz = await getViz()
    if (my !== seq) return
    const svg = viz.renderSVGElement(props.dot)
    if (my !== seq) return
    if (mountSvg(svg)) status.value = 'ok'
  } catch (e) {
    if (my !== seq) return
    status.value = 'fallback'
    const detail = e instanceof Error ? e.message.split('\n')[0] : ''
    reason.value = `图形渲染失败，已降级显示 DOT 原文${detail ? `（${detail}）` : ''}`
  }
}

watch(() => props.dot, render, { immediate: true })
onBeforeUnmount(() => {
  seq++
})

function changeZoom(delta: number): void {
  zoom.value = Math.min(3, Math.max(0.3, Math.round((zoom.value + delta) * 10) / 10))
}

function downloadDot(): void {
  saveText(props.filename, props.dot, 'text/vnd.graphviz;charset=utf-8')
}

function downloadSvg(): void {
  const svg = host.value?.querySelector('svg')
  if (!svg) return
  saveText(props.filename.replace(/\.dot$/, '') + '.svg', new XMLSerializer().serializeToString(svg), 'image/svg+xml')
}
</script>

<template>
  <div class="dot-viewer">
    <div class="bar">
      <button type="button" :disabled="status !== 'ok'" @click="changeZoom(-0.2)" aria-label="缩小">−</button>
      <span class="zoom">{{ Math.round(zoom * 100) }}%</span>
      <button type="button" :disabled="status !== 'ok'" @click="changeZoom(0.2)" aria-label="放大">+</button>
      <button type="button" :disabled="status !== 'ok'" @click="zoom = 1">重置</button>
      <span class="spacer"></span>
      <button type="button" :disabled="!dot" @click="downloadDot">下载 DOT</button>
      <button type="button" :disabled="status !== 'ok'" @click="downloadSvg">下载 SVG</button>
    </div>

    <div v-if="status === 'fallback'" class="notice warn" role="alert">{{ reason }}</div>
    <div v-if="status === 'loading'" class="empty">正在渲染图形…</div>
    <div v-if="status === 'idle'" class="empty">暂无图形数据</div>

    <pre v-if="showSource" class="source mono">{{ dot }}</pre>
    <div v-show="status === 'ok'" class="canvas">
      <div ref="host" class="svg-host" :style="{ transform: `scale(${zoom})` }"></div>
    </div>
  </div>
</template>

<style scoped>
.dot-viewer {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
}
.bar {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-bottom: 1px solid var(--border);
  background: #fafbfd;
}
.bar .spacer { flex: 1; }
.zoom { width: 44px; text-align: center; color: var(--muted); font-size: 13px; }
.canvas {
  flex: 1;
  min-height: 0;
  overflow: auto;
  padding: 12px;
  background: #fff;
}
.svg-host { transform-origin: 0 0; display: inline-block; }
.source {
  flex: 1;
  min-height: 0;
  margin: 0;
  padding: 12px;
  overflow: auto;
  font-size: 13px;
  white-space: pre;
}
</style>
