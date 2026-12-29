/** 与后端 backend/app/models/schemas.py 一一对应。 */

export type Severity = 'error' | 'warning'
export type TargetArch = 'riscv64' | 'riscv32'

export interface CompileOptions {
  includeTokens?: boolean
  includeTree?: boolean
  target?: TargetArch
}

export interface CompileRequest {
  source: string
  sourceName?: string
  options?: CompileOptions
}

export interface Diagnostic {
  severity: Severity
  phase: string
  code: string
  message: string
  line?: number | null
  column?: number | null
  endLine?: number | null
  endColumn?: number | null
}

export interface TokenInfo {
  type: string
  text: string
  channel: number
  line: number
  column: number
}

/** 符号表条目（核心 SemanticChecker 输出）。 */
export interface SymbolInfo {
  name: string
  kind: string
  type: string
  scope: string
  line: number
  column: number
  signature?: string
}

export interface Semantics {
  env: Record<string, number>
  logs: string[]
  symbols: SymbolInfo[]
}

export interface FunctionArtifact {
  name: string
  cfgDot: string
}

export interface ArtifactInfo {
  name: string
  kind: string
  size: number
}

export interface CompilationResult {
  id: string
  success: boolean
  phase: string
  durationMs: number
  sourceName: string
  diagnostics: Diagnostic[]
  tokens: TokenInfo[]
  parseTree: string | null
  parseTreeIndented: string | null
  semantics: Semantics | null
  ir: string | null
  assembly: string | null
  callGraphDot: string | null
  functions: FunctionArtifact[]
  artifacts: ArtifactInfo[]
}

export interface ApiErrorBody {
  code: string
  message: string
  detail?: string | null
}

export interface ExampleItem {
  id: string
  title: string
  source: string
}

export interface MetaInfo {
  backendVersion: string
  core: string
  maxSourceBytes: number
  compileTimeoutSec: number
  maxConcurrency: number
}

export type TabKey = 'diagnostics' | 'tokens' | 'tree' | 'semantics' | 'ir' | 'cfg' | 'callgraph' | 'asm'
