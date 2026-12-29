<script setup lang="ts">
import { computed, ref } from 'vue'
import { copyText, saveText } from '../utils/download'

const props = withDefaults(defineProps<{
  /** 文本内容；一律以文本节点渲染，不做 HTML 注入 */
  text: string | null
  filename: string
  empty?: string
  lineNumbers?: boolean
}>(), { lineNumbers: true })

const copied = ref(false)
const lines = computed(() => (props.text ?? '').split('\n'))

async function onCopy(): Promise<void> {
  if (!props.text) return
  copied.value = await copyText(props.text)
  setTimeout(() => (copied.value = false), 1500)
}
</script>

<template>
  <div class="text-view">
    <div v-if="!text" class="empty">{{ empty ?? '暂无内容' }}</div>
    <template v-else>
      <div class="bar">
        <button type="button" @click="onCopy">{{ copied ? '已复制' : '复制' }}</button>
        <button type="button" @click="saveText(filename, text)">下载 {{ filename }}</button>
      </div>
      <div class="body">
        <pre v-if="lineNumbers !== false" class="gutter mono" aria-hidden="true">{{ lines.map((_, i) => i + 1).join('\n') }}</pre>
        <pre class="code mono">{{ text }}</pre>
      </div>
    </template>
  </div>
</template>

<style scoped>
.text-view { display: flex; flex-direction: column; height: 100%; min-height: 0; }
.bar {
  display: flex;
  gap: 6px;
  padding: 6px 12px;
  border-bottom: 1px solid var(--border);
  background: #fafbfd;
}
.body { flex: 1; min-height: 0; overflow: auto; display: flex; align-items: flex-start; }
pre { margin: 0; padding: 10px 12px; font-size: 13px; line-height: 1.6; }
.gutter {
  position: sticky;
  left: 0;
  text-align: right;
  color: #94a3b8;
  background: #f8fafc;
  border-right: 1px solid #e5e7eb;
  user-select: none;
}
.code { flex: 1; white-space: pre; }
</style>
