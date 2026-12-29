<script setup lang="ts">
import { computed } from 'vue'
import type { TokenInfo } from '../types'

const props = defineProps<{ tokens: TokenInfo[] }>()

const CHANNEL_NAME: Record<number, string> = { 0: '默认', 1: '隐藏' }

/** 超大 Token 流只渲染前若干行，避免卡顿 */
const LIMIT = 2000
const shown = computed(() => props.tokens.slice(0, LIMIT))
</script>

<template>
  <div v-if="tokens.length === 0" class="empty">暂无 Token（词法分析未产出或已关闭）</div>
  <div v-else>
    <div class="meta">共 {{ tokens.length }} 个 Token（含隐藏通道的注释）<template v-if="tokens.length > LIMIT">，仅显示前 {{ LIMIT }} 个，完整内容请下载 tokens.json</template></div>
    <table class="grid">
      <thead>
        <tr>
          <th style="width: 56px">序号</th>
          <th style="width: 150px">类型</th>
          <th>文本</th>
          <th style="width: 70px">通道</th>
          <th style="width: 56px">行</th>
          <th style="width: 56px">列</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="(t, i) in shown" :key="i" :class="{ hidden: t.channel !== 0 }">
          <td>{{ i + 1 }}</td>
          <td class="mono">{{ t.type }}</td>
          <td class="mono text">{{ t.text }}</td>
          <td>{{ CHANNEL_NAME[t.channel] ?? t.channel }}</td>
          <td>{{ t.line }}</td>
          <td>{{ t.column }}</td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<style scoped>
.meta { padding: 8px 12px; color: var(--muted); font-size: 13px; }
tr.hidden td { color: #94a3b8; }
td.text { white-space: pre-wrap; word-break: break-all; max-width: 420px; }
</style>
