// 端到端冒烟：真实 Chrome + 真实后端（http://127.0.0.1:8000）
import puppeteer from 'puppeteer-core'

const CHROME = process.env.CHROME_BIN ?? 'C:/Program Files/Google/Chrome/Application/chrome.exe'
const URL = process.env.TEST_URL ?? 'http://127.0.0.1:8000/'
const results = []
const check = (name, ok, extra = '') => {
  results.push(ok)
  console.log(`${ok ? 'PASS' : 'FAIL'}  ${name}${extra ? '  ' + extra : ''}`)
}

const browser = await puppeteer.launch({ executablePath: CHROME, headless: true })
const page = await browser.newPage()
await page.setViewport({ width: 1440, height: 900 })
const pageErrors = []
page.on('pageerror', (e) => pageErrors.push(String(e)))
page.on('console', (m) => { if (m.type() === 'error') pageErrors.push(m.text()) })

const setSource = async (text) => {
  await page.click('.cm-content')
  await page.keyboard.down('Control'); await page.keyboard.press('KeyA'); await page.keyboard.up('Control')
  await page.keyboard.press('Backspace')
  await page.evaluate((t) => {
    const el = document.querySelector('.cm-content')
    const dt = new DataTransfer(); dt.setData('text/plain', t)
    el.dispatchEvent(new ClipboardEvent('paste', { clipboardData: dt, bubbles: true, cancelable: true }))
  }, text)
}
const tab = async (label) => {
  const handle = await page.evaluateHandle((l) => [...document.querySelectorAll('[role=tab]')].find((b) => b.textContent.trim().startsWith(l)), label)
  await handle.asElement().click()
}
const compile = async () => {
  await page.click('button.primary')
  await page.waitForFunction(() => !document.querySelector('button.primary').disabled && document.querySelector('.summary .tag'), { timeout: 30000 })
}

await page.goto(URL, { waitUntil: 'networkidle0' })
check('页面加载，编辑器已挂载', !!(await page.$('.cm-editor')))
check('标题为中文', (await page.title()).includes('在线编译器'))
check('8 个结果 Tab', (await page.$$('[role=tab]')).length === 8)
await page.waitForFunction(() => document.querySelectorAll('#example-select option').length > 5)
check('示例下拉已加载', (await page.$$('#example-select option')).length >= 9)

// 1. 载入 if 示例并编译
await page.select('#example-select', '06-if')
const loaded = await page.$eval('.cm-content', (e) => e.textContent)
check('选择示例后编辑器内容切换', loaded.includes('pick'))
await compile()
check('编译成功标签', (await page.$eval('.summary .tag', (e) => e.textContent)).includes('编译成功'))
await tab('控制流图')
await page.waitForSelector('.dot-viewer svg', { timeout: 20000 })
const cfg = await page.$eval('.dot-viewer svg', (s) => ({
  nodes: s.querySelectorAll('g.node').length,
  edges: s.querySelectorAll('g.edge').length,
  text: s.textContent,
}))
const fnOptions = await page.$$eval('#cfg-fn option', (o) => o.map((x) => x.value))
check('CFG 函数下拉含 pick/main', fnOptions.includes('pick') && fnOptions.includes('main'), fnOptions.join(','))
await page.select('#cfg-fn', 'pick')
await page.waitForFunction(() => document.querySelectorAll('.dot-viewer svg g.node').length >= 4, { timeout: 15000 })
const pickSvg = await page.$eval('.dot-viewer svg', (s) => ({ n: s.querySelectorAll('g.node').length, e: s.querySelectorAll('g.edge').length, t: s.textContent }))
check('pick 的 CFG 至少 4 个基本块', pickSvg.n >= 4, `nodes=${pickSvg.n} edges=${pickSvg.e}`)
check('CFG 含 T/F 分叉标注', /\bT\b/.test(pickSvg.t) && /\bF\b/.test(pickSvg.t))
check('SVG 中没有 script', (await page.$$('.dot-viewer svg script')).length === 0)

await tab('调用图')
await page.waitForFunction(() => document.querySelector('.cg .dot-viewer svg'), { timeout: 15000 })
check('调用图渲染出节点', (await page.$$('.cg svg g.node')).length === 2)

await tab('LLVM IR')
const ir = await page.evaluate(() => {
  const el = [...document.querySelectorAll('.text-view .code')].find((e) => e.offsetParent !== null)
  return el?.textContent ?? ''
})
check('IR 页显示 define', ir.includes('define i32 @pick'))
await tab('RISC-V')
const asm = await page.$eval('.text-view .code', (e) => e.textContent)
check('汇编页显示 riscv', asm.includes('.attribute') || asm.includes('ret'))
await tab('Token')
check('Token 表有行', (await page.$$('table.grid tbody tr')).length > 20)
await tab('语法树')
check('语法树页有内容', (await page.$eval('.text-view .code', (e) => e.textContent)).includes('funcDef'))
await tab('语义')
check('语义页有符号表', (await page.$$('.sem table.grid')).length >= 2)
check('产物下载链接', (await page.$$('.downloads a')).length >= 8)

// 2. 语法错误并点击定位
await page.select('#example-select', '08-error-syntax')
await compile()
check('语法错误 → 编译失败标签', (await page.$eval('.summary .tag', (e) => e.textContent)).includes('失败'))
const rows = await page.$$('table.grid tbody tr.row-click')
check('诊断列表有可点击行', rows.length >= 1)
await rows[0].click()
const marked = await page.$$('.cm-diag-error')
check('编辑器显示错误波浪线标记', marked.length >= 1)
const sel = await page.evaluate(() => window.getSelection()?.toString() ?? '')
check('点击诊断后编辑器获得焦点', await page.evaluate(() => !!document.activeElement?.closest('.cm-editor')), `selection="${sel}"`)

// 3. 语义错误
await page.select('#example-select', '09-error-semantic')
await compile()
const diagText = await page.$eval('table.grid', (e) => e.textContent)
check('语义错误含 未定义函数/参数个数', diagText.includes('未定义的函数') && diagText.includes('需要 1 个参数'))

// 4. DOT 降级：把 viz 渲染的输入替换为非法 DOT —— 通过拦截 compile 响应注入非法 cfgDot
await page.setRequestInterception(true)
page.on('request', async (req) => {
  if (req.url().endsWith('/api/v1/compilations') && req.method() === 'POST') {
    const resp = await fetch(req.url(), { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: req.postData() })
    const data = await resp.json()
    if (data.functions?.length) data.functions[0].cfgDot = 'digraph { this is ((( not valid'
    req.respond({ status: 200, contentType: 'application/json', body: JSON.stringify(data) })
  } else req.continue()
})
await page.select('#example-select', '05-calls')
await compile()
await tab('控制流图')
await page.waitForSelector('.dot-viewer .notice.warn', { timeout: 15000 })
check('非法 DOT 降级：显示提示', (await page.$eval('.dot-viewer .notice.warn', (e) => e.textContent)).includes('降级'))
check('非法 DOT 降级：显示 DOT 原文', (await page.$eval('.dot-viewer pre.source', (e) => e.textContent)).includes('not valid'))
page.removeAllListeners('request'); await page.setRequestInterception(false)

// 5. 后端不可达
await page.setOfflineMode(true)
await page.select('#example-select', '01-constant')
await page.click('button.primary')
await page.waitForSelector('.banner', { timeout: 10000 })
check('断网时显示可读错误而非白屏', (await page.$eval('.banner', (e) => e.textContent)).includes('无法连接'))
await page.setOfflineMode(false)

// 6. 响应式布局
await page.setViewport({ width: 900, height: 900 })
const cols = await page.$eval('.main', (e) => getComputedStyle(e).gridTemplateColumns.split(' ').length)
check('<1024px 上下堆叠', cols === 1)

await page.setViewport({ width: 1440, height: 900 })
await page.screenshot({ path: process.env.SHOT ?? 'shot.png' })

const realErrors = pageErrors.filter((e) => !e.includes('ERR_INTERNET_DISCONNECTED'))
check('无控制台/页面错误', realErrors.length === 0, realErrors.slice(0, 3).join(' | '))
await browser.close()
const failed = results.filter((x) => !x).length
console.log(`\n${results.length - failed}/${results.length} passed`)
process.exit(failed ? 1 : 0)
