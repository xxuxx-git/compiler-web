<script setup lang="ts">
import { defaultKeymap, history, historyKeymap, indentWithTab } from '@codemirror/commands'
import {
  bracketMatching,
  HighlightStyle,
  indentOnInput,
  syntaxHighlighting,
} from '@codemirror/language'
import { EditorState, StateEffect, StateField } from '@codemirror/state'
import type { Range, Text } from '@codemirror/state'
import { Decoration, drawSelection, EditorView, highlightActiveLine, keymap, lineNumbers } from '@codemirror/view'
import type { DecorationSet } from '@codemirror/view'
import { tags as t } from '@lezer/highlight'
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import type { Diagnostic } from '../types'
import { cymbolLanguage } from '../utils/cymbolLanguage'

const props = defineProps<{
  modelValue: string
  diagnostics: Diagnostic[]
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void
  (e: 'compile'): void
}>()

const host = ref<HTMLDivElement | null>(null)
let view: EditorView | null = null

const setMarks = StateEffect.define<DecorationSet>()

/** 诊断标记：编辑后位置会错位，因此文档一旦改动就清除。 */
const marksField = StateField.define<DecorationSet>({
  create: () => Decoration.none,
  update(value, tr) {
    for (const e of tr.effects) {
      if (e.is(setMarks)) return e.value
    }
    return tr.docChanged ? Decoration.none : value
  },
  provide: (f) => EditorView.decorations.from(f),
})

const highlight = HighlightStyle.define([
  { tag: t.keyword, color: '#7c3aed', fontWeight: '600' },
  { tag: t.comment, color: '#6b7280', fontStyle: 'italic' },
  { tag: t.number, color: '#b45309' },
  { tag: t.operator, color: '#0e7490' },
  { tag: t.variableName, color: '#1f2937' },
  { tag: t.punctuation, color: '#6b7280' },
])

const theme = EditorView.theme({
  '&': { height: '100%', fontSize: '14px', backgroundColor: '#fff' },
  '&.cm-focused': { outline: 'none' },
  '.cm-scroller': { fontFamily: "Consolas, 'Cascadia Mono', 'Courier New', monospace", lineHeight: '1.6' },
  '.cm-gutters': { backgroundColor: '#f8fafc', color: '#94a3b8', borderRight: '1px solid #e5e7eb' },
  '.cm-activeLine': { backgroundColor: '#f1f5f9' },
  '.cm-activeLineGutter': { backgroundColor: '#e2e8f0' },
  '.cm-diag-error': {
    textDecoration: 'underline wavy #dc2626',
    textUnderlineOffset: '3px',
    backgroundColor: 'rgba(220, 38, 38, 0.12)',
  },
  '.cm-diag-warning': {
    textDecoration: 'underline wavy #d97706',
    textUnderlineOffset: '3px',
    backgroundColor: 'rgba(217, 119, 6, 0.1)',
  },
})

/** 诊断的行列（1 起始）转文档偏移；位置无效返回 null。 */
function toRange(doc: Text, d: Diagnostic): { from: number; to: number } | null {
  const line = d.line
  if (!line || line < 1 || line > doc.lines) return null
  const l = doc.line(line)
  const from = Math.min(l.from + Math.max((d.column ?? 1) - 1, 0), l.to)
  let to = from + 1
  if (d.endLine && d.endColumn && d.endLine >= 1 && d.endLine <= doc.lines) {
    const el = doc.line(d.endLine)
    to = Math.min(el.from + Math.max(d.endColumn - 1, 0), el.to)
  }
  to = Math.min(Math.max(to, from), doc.length)
  if (to <= from) {
    // 位置落在行尾（如缺少分号）：向前取一个字符使标记可见
    const start = Math.max(l.from, from - 1)
    if (start >= from) return null
    return { from: start, to: from }
  }
  return { from, to }
}

function buildMarks(doc: Text, diags: Diagnostic[]): DecorationSet {
  const ranges: Range<Decoration>[] = []
  for (const d of diags) {
    const r = toRange(doc, d)
    if (!r) continue
    ranges.push(
      Decoration.mark({
        class: d.severity === 'error' ? 'cm-diag-error' : 'cm-diag-warning',
        attributes: { title: d.message },
      }).range(r.from, r.to),
    )
  }
  return Decoration.set(ranges, true)
}

function applyMarks(): void {
  if (!view) return
  view.dispatch({ effects: setMarks.of(buildMarks(view.state.doc, props.diagnostics)) })
}

/** 选中诊断对应的源码区间并滚动到可见位置。 */
function reveal(d: Diagnostic): void {
  if (!view) return
  const r = toRange(view.state.doc, d)
  if (!r) return
  view.dispatch({
    selection: { anchor: r.from, head: r.to },
    effects: EditorView.scrollIntoView(r.from, { y: 'center' }),
  })
  view.focus()
}

defineExpose({ reveal })

onMounted(() => {
  if (!host.value) return
  view = new EditorView({
    parent: host.value,
    state: EditorState.create({
      doc: props.modelValue,
      extensions: [
        lineNumbers(),
        EditorView.lineWrapping,
        highlightActiveLine(),
        drawSelection(),
        history(),
        indentOnInput(),
        bracketMatching(),
        cymbolLanguage,
        syntaxHighlighting(highlight),
        marksField,
        theme,
        EditorState.tabSize.of(4),
        keymap.of([
          {
            key: 'Mod-Enter',
            run: () => {
              emit('compile')
              return true
            },
          },
          indentWithTab,
          ...defaultKeymap,
          ...historyKeymap,
        ]),
        EditorView.contentAttributes.of({ 'aria-label': '源码编辑器', spellcheck: 'false' }),
        EditorView.updateListener.of((u) => {
          if (u.docChanged) emit('update:modelValue', u.state.doc.toString())
        }),
      ],
    }),
  })
  applyMarks()
})

onBeforeUnmount(() => {
  view?.destroy()
  view = null
})

watch(
  () => props.modelValue,
  (v) => {
    if (view && v !== view.state.doc.toString()) {
      view.dispatch({ changes: { from: 0, to: view.state.doc.length, insert: v } })
    }
  },
)

watch(() => props.diagnostics, applyMarks)
</script>

<template>
  <div ref="host" class="editor-host"></div>
</template>

<style scoped>
.editor-host {
  height: 100%;
  min-height: 0;
}
</style>
