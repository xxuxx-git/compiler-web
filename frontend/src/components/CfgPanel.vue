<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import type { FunctionArtifact } from '../types'
import DotViewer from './DotViewer.vue'

const props = defineProps<{ functions: FunctionArtifact[] }>()

const selected = ref('')

watch(
  () => props.functions,
  (fns) => {
    if (!fns.some((f) => f.name === selected.value)) selected.value = fns[0]?.name ?? ''
  },
  { immediate: true },
)

const current = computed(() => props.functions.find((f) => f.name === selected.value) ?? null)
</script>

<template>
  <div v-if="functions.length === 0" class="empty">暂无控制流图（编译未走到中间代码阶段）</div>
  <div v-else class="cfg">
    <div class="pick">
      <label for="cfg-fn">函数</label>
      <select id="cfg-fn" v-model="selected">
        <option v-for="f in functions" :key="f.name" :value="f.name">{{ f.name }}</option>
      </select>
      <span class="hint">共 {{ functions.length }} 个函数，每个函数一张 CFG（节点为基本块，T/F 为条件分支）</span>
    </div>
    <DotViewer v-if="current" class="viewer" :dot="current.cfgDot" :filename="`${current.name}.dot`" />
  </div>
</template>

<style scoped>
.cfg { display: flex; flex-direction: column; height: 100%; min-height: 0; }
.pick {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-bottom: 1px solid var(--border);
}
.hint { color: var(--muted); font-size: 12px; }
.viewer { flex: 1; min-height: 0; }
</style>
