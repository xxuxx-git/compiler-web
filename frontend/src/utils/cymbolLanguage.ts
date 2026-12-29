import { StreamLanguage } from '@codemirror/language'

/** CymbolSimple 关键字（与 CymbolSimple.g4 的词法规约一致）。 */
export const KEYWORDS: ReadonlySet<string> = new Set(['int', 'void', 'if', 'else', 'return'])

interface LexState {
  // 是否处于跨行的多行注释内部
  block: boolean
}

export const cymbolLanguage = StreamLanguage.define<LexState>({
  name: 'cymbol',
  startState: () => ({ block: false }),
  token(stream, state) {
    if (state.block) {
      while (!stream.eol()) {
        if (stream.match('*/')) {
          state.block = false
          break
        }
        stream.next()
      }
      return 'comment'
    }
    if (stream.eatSpace()) return null
    if (stream.match('//')) {
      stream.skipToEnd()
      return 'comment'
    }
    if (stream.match('/*')) {
      state.block = true
      while (!stream.eol()) {
        if (stream.match('*/')) {
          state.block = false
          break
        }
        stream.next()
      }
      return 'comment'
    }
    if (stream.match(/^\d+/)) return 'number'
    if (stream.match(/^[A-Za-z_]\w*/)) {
      return KEYWORDS.has(stream.current()) ? 'keyword' : 'variableName'
    }
    const ch = stream.next()
    if (!ch) return null
    if ('+-*/='.includes(ch)) return 'operator'
    if ('(){};,'.includes(ch)) return 'punctuation'
    return null
  },
  languageData: {
    commentTokens: { line: '//', block: { open: '/*', close: '*/' } },
    closeBrackets: { brackets: ['(', '{'] },
  },
})
