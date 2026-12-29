<script setup lang="ts">
import DotViewer from './DotViewer.vue'

defineProps<{ dot: string | null }>()
</script>

<template>
  <div v-if="!dot" class="empty">暂无函数调用图（需通过语义分析）</div>
  <div v-else class="cg">
    <div class="legend">
      节点为函数，有向边为调用关系；
      <span class="dot" style="background: #87cefa"></span>int
      <span class="dot" style="background: #ffd700"></span>void
    </div>
    <DotViewer class="viewer" :dot="dot" filename="callgraph.dot" />
  </div>
</template>

<style scoped>
.cg { display: flex; flex-direction: column; height: 100%; min-height: 0; }
.legend { padding: 8px 12px; color: var(--muted); font-size: 12px; border-bottom: 1px solid var(--border); }
.dot { display: inline-block; width: 10px; height: 10px; border-radius: 50%; margin: 0 4px 0 8px; vertical-align: middle; }
.viewer { flex: 1; min-height: 0; }
</style>
