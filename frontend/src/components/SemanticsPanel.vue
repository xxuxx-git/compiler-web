<script setup lang="ts">
import { computed } from 'vue'
import type { Semantics } from '../types'

const props = defineProps<{ semantics: Semantics | null }>()

const KIND_LABEL: Record<string, string> = { function: '函数', param: '参数', variable: '变量' }

const envEntries = computed(() => Object.entries(props.semantics?.env ?? {}))
</script>

<template>
  <div v-if="!semantics" class="empty">暂无语义分析结果</div>
  <div v-else class="sem">
    <section>
      <h3>属性文法动作输出 <small>（CymbolSimple.g4 内联动作与 MyCymbolVisitor 求值）</small></h3>
      <pre v-if="semantics.logs.length" class="logs mono">{{ semantics.logs.join('\n') }}</pre>
      <div v-else class="empty">无输出</div>
    </section>

    <section>
      <h3>符号表 <small>（作用域与声明位置）</small></h3>
      <table v-if="semantics.symbols.length" class="grid">
        <thead>
          <tr><th>名称</th><th>种类</th><th>类型</th><th>作用域</th><th>位置</th><th>签名</th></tr>
        </thead>
        <tbody>
          <tr v-for="(s, i) in semantics.symbols" :key="i">
            <td class="mono">{{ s.name }}</td>
            <td>{{ KIND_LABEL[s.kind] ?? s.kind }}</td>
            <td class="mono">{{ s.type }}</td>
            <td class="mono">{{ s.scope }}</td>
            <td class="mono">{{ s.line }}:{{ s.column }}</td>
            <td class="mono">{{ s.signature ?? '' }}</td>
          </tr>
        </tbody>
      </table>
      <div v-else class="empty">无符号</div>
    </section>

    <section>
      <h3>变量求值环境 <small>（env）</small></h3>
      <table v-if="envEntries.length" class="grid">
        <thead><tr><th>变量</th><th>值</th></tr></thead>
        <tbody>
          <tr v-for="[k, v] in envEntries" :key="k">
            <td class="mono">{{ k }}</td>
            <td class="mono">{{ v }}</td>
          </tr>
        </tbody>
      </table>
      <div v-else class="empty">无变量</div>
    </section>
  </div>
</template>

<style scoped>
.sem { padding: 4px 0 16px; }
h3 { margin: 14px 12px 6px; font-size: 14px; }
h3 small { color: var(--muted); font-weight: 400; }
.logs {
  margin: 0 12px;
  padding: 10px 12px;
  background: #f8fafc;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  font-size: 13px;
  line-height: 1.6;
  white-space: pre-wrap;
  max-height: 260px;
  overflow: auto;
}
</style>
