import { mount } from '@vue/test-utils'
import { nextTick } from 'vue'
import { describe, expect, it } from 'vitest'
import DiagnosticsPanel from '../src/components/DiagnosticsPanel.vue'
import DotViewer from '../src/components/DotViewer.vue'
import TextView from '../src/components/TextView.vue'
import TokenTable from '../src/components/TokenTable.vue'
import type { Diagnostic, TokenInfo } from '../src/types'
import { formatBytes } from '../src/utils/download'

const positioned: Diagnostic = {
  severity: 'error',
  phase: 'syntax',
  code: 'SYNTAX_ERROR',
  message: "缺少 ';'，出现在 '}' 附近",
  line: 1,
  column: 15,
  endLine: 1,
  endColumn: 16,
}

const unpositioned: Diagnostic = {
  severity: 'warning',
  phase: 'semantic',
  code: 'SEM_MISSING_RETURN',
  message: 'int 函数并非所有路径都有 return',
}

describe('DiagnosticsPanel', () => {
  it('有位置的诊断可点击并发出 select，无位置的不触发', async () => {
    const wrapper = mount(DiagnosticsPanel, { props: { diagnostics: [positioned, unpositioned] } })
    const rows = wrapper.findAll('tbody tr')

    expect(rows).toHaveLength(2)
    expect(rows[0].classes()).toContain('row-click')
    expect(rows[0].text()).toContain('语法')
    expect(rows[0].text()).toContain('1:15')
    expect(rows[1].classes()).not.toContain('row-click')

    await rows[0].trigger('click')
    expect(wrapper.emitted('select')).toEqual([[positioned]])

    await rows[1].trigger('click')
    expect(wrapper.emitted('select')).toHaveLength(1)
  })

  it('键盘 Enter 同样触发定位', async () => {
    const wrapper = mount(DiagnosticsPanel, { props: { diagnostics: [positioned] } })
    await wrapper.find('tbody tr').trigger('keydown.enter')
    expect(wrapper.emitted('select')).toEqual([[positioned]])
  })

  it('空诊断显示通过提示', () => {
    const wrapper = mount(DiagnosticsPanel, { props: { diagnostics: [] } })
    expect(wrapper.text()).toContain('没有诊断信息，编译通过')
  })
})

describe('TokenTable', () => {
  it('渲染默认与隐藏通道，并把隐藏行标灰', () => {
    const tokens: TokenInfo[] = [
      { type: 'INT_KW', text: 'int', channel: 0, line: 1, column: 1 },
      { type: 'LINE_COMMENT', text: '// 注释', channel: 1, line: 1, column: 5 },
    ]
    const wrapper = mount(TokenTable, { props: { tokens } })
    const rows = wrapper.findAll('tbody tr')

    expect(rows).toHaveLength(2)
    expect(rows[0].classes()).not.toContain('hidden')
    expect(rows[1].classes()).toContain('hidden')
    expect(wrapper.text()).toContain('隐藏')
    expect(wrapper.text()).toContain('// 注释')
    expect(wrapper.text()).toContain('共 2 个 Token')
  })

  it('空 Token 显示占位文案', () => {
    const wrapper = mount(TokenTable, { props: { tokens: [] } })
    expect(wrapper.text()).toContain('暂无 Token')
  })
})

describe('TextView', () => {
  it('源码文本按文本渲染，不解析为 HTML 元素', () => {
    const payload = '<img src="x" onerror="alert(1)">\nsecond line'
    const wrapper = mount(TextView, { props: { text: payload, filename: 'out.ll' } })

    expect(wrapper.find('img').exists()).toBe(false)
    expect(wrapper.find('.code').text()).toContain('<img src="x"')
    expect(wrapper.find('.gutter').text()).toContain('2')
  })

  it('空内容显示自定义占位', () => {
    const wrapper = mount(TextView, {
      props: { text: null, filename: 'out.ll', empty: '暂无 LLVM IR' },
    })
    expect(wrapper.text()).toContain('暂无 LLVM IR')
    expect(wrapper.find('.code').exists()).toBe(false)
  })
})

describe('DotViewer 大图降级', () => {
  it('节点/边超过上限时显示 DOT 原文与提示，不启动渲染', async () => {
    const edges = Array.from({ length: 201 }, (_, i) => `  a${i} -> b${i};`).join('\n')
    const dot = `digraph G {\n${edges}\n}\n`
    const wrapper = mount(DotViewer, { props: { dot, filename: 'callgraph.dot' } })
    await nextTick()

    expect(wrapper.find('.notice.warn').text()).toContain('图过大')
    expect(wrapper.find('pre.source').text()).toContain('a200 -> b200')
    expect(wrapper.find('svg').exists()).toBe(false)
  })

  it('空 DOT 显示暂无图形数据', async () => {
    const wrapper = mount(DotViewer, { props: { dot: '   ', filename: 'callgraph.dot' } })
    await nextTick()
    expect(wrapper.text()).toContain('暂无图形数据')
  })
})

describe('formatBytes', () => {
  it('格式化字节与 KB', () => {
    expect(formatBytes(0)).toBe('0 B')
    expect(formatBytes(1023)).toBe('1023 B')
    expect(formatBytes(1024)).toBe('1.0 KB')
    expect(formatBytes(1536)).toBe('1.5 KB')
  })
})
