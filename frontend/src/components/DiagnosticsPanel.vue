<script setup lang="ts">
import type { Diagnostic } from '../types'

defineProps<{ diagnostics: Diagnostic[] }>()
const emit = defineEmits<{ (e: 'select', d: Diagnostic): void }>()

const PHASE_LABEL: Record<string, string> = {
  lex: '词法',
  syntax: '语法',
  semantic: '语义',
  ir: '中间代码',
  target: '目标代码',
  system: '系统',
}

function hasPos(d: Diagnostic): boolean {
  return typeof d.line === 'number' && d.line > 0
}

function position(d: Diagnostic): string {
  return hasPos(d) ? `${d.line}:${d.column ?? 1}` : '—'
}

function onSelect(d: Diagnostic): void {
  if (hasPos(d)) emit('select', d)
}
</script>

<template>
  <div v-if="diagnostics.length === 0" class="notice ok">没有诊断信息，编译通过。</div>
  <table v-else class="grid">
    <thead>
      <tr>
        <th style="width: 64px">级别</th>
        <th style="width: 72px">阶段</th>
        <th style="width: 72px">行:列</th>
        <th style="width: 190px">错误码</th>
        <th>消息</th>
      </tr>
    </thead>
    <tbody>
      <tr
        v-for="(d, i) in diagnostics"
        :key="i"
        :class="{ 'row-click': hasPos(d) }"
        :tabindex="hasPos(d) ? 0 : undefined"
        :role="hasPos(d) ? 'button' : undefined"
        :title="hasPos(d) ? '点击定位到源码' : undefined"
        @click="onSelect(d)"
        @keydown.enter.prevent="onSelect(d)"
      >
        <td>
          <span class="tag" :class="d.severity">{{ d.severity === 'error' ? '错误' : '警告' }}</span>
        </td>
        <td>{{ PHASE_LABEL[d.phase] ?? d.phase }}</td>
        <td class="mono">{{ position(d) }}</td>
        <td class="mono">{{ d.code }}</td>
        <td>{{ d.message }}</td>
      </tr>
    </tbody>
  </table>
</template>

<style scoped>
.row-click { cursor: pointer; }
.row-click:hover { background: #eff6ff !important; }
</style>
