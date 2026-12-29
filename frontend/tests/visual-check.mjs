// 视觉巡检：真实 Chrome + 本地单端口后端（http://127.0.0.1:8000）
// 用法: VISUAL_PREFIX=visual-round1 node tests/visual-check.mjs
import puppeteer from 'puppeteer-core'

const CHROME = process.env.CHROME_BIN ?? 'C:/Program Files/Google/Chrome/Application/chrome.exe'
const URL = process.env.VISUAL_URL ?? 'http://127.0.0.1:8000/'
const PREFIX = process.env.VISUAL_PREFIX ?? 'visual-round1'

const browser = await puppeteer.launch({ executablePath: CHROME, headless: true })
const page = await browser.newPage()
const errors = []
page.on('pageerror', (e) => errors.push(String(e)))
page.on('console', (m) => { if (m.type() === 'error') errors.push(m.text()) })
const wait = (ms) => new Promise((r) => setTimeout(r, ms))

const clickTab = async (label) => {
  await page.evaluate((l) => {
    const btn = [...document.querySelectorAll('[role=tab]')].find((b) => b.textContent.trim().startsWith(l))
    btn?.click()
  }, label)
}
const compile = async () => {
  await page.click('button.primary')
  await page.waitForFunction(
    () => !document.querySelector('button.primary').disabled && document.querySelector('.summary .tag'),
    { timeout: 30000 },
  )
}
const metrics = () => page.evaluate(() => {
  const main = document.querySelector('.main')?.getBoundingClientRect()
  const left = document.querySelector('.left')?.getBoundingClientRect()
  const right = document.querySelector('.right')?.getBoundingClientRect()
  return {
    innerWidth: window.innerWidth,
    scrollWidth: document.documentElement.scrollWidth,
    overflowX: document.documentElement.scrollWidth > window.innerWidth + 1,
    columns: getComputedStyle(document.querySelector('.main')).gridTemplateColumns.split(' ').length,
    main: main ? { x: Math.round(main.x), width: Math.round(main.width) } : null,
    left: left ? { x: Math.round(left.x), width: Math.round(left.width) } : null,
    right: right ? { x: Math.round(right.x), width: Math.round(right.width) } : null,
  }
})

await page.setViewport({ width: 1440, height: 900 })
await page.goto(URL, { waitUntil: 'networkidle0' })
await page.waitForSelector('.cm-editor')
await page.waitForFunction(() => document.querySelectorAll('#example-select option').length > 5)
await page.select('#example-select', '06-if')
await compile()

await clickTab('控制流图')
await page.select('#cfg-fn', 'pick')
await page.waitForFunction(() => document.querySelectorAll('.dot-viewer svg g.node').length >= 4, { timeout: 20000 })
await wait(400)
await page.screenshot({ path: `${PREFIX}-desktop-cfg.png` })
console.log('DESKTOP_CFG', JSON.stringify(await metrics()))

await clickTab('LLVM IR')
await page.waitForFunction(() => {
  const el = [...document.querySelectorAll('.text-view .code')].find((e) => e.offsetParent !== null)
  return el?.textContent.includes('define i32 @pick')
}, { timeout: 10000 })
const irInfo = await page.evaluate(() => {
  const code = [...document.querySelectorAll('.text-view .code')].find((e) => e.offsetParent !== null)
  const gutter = [...document.querySelectorAll('.text-view .gutter')].find((e) => e.offsetParent !== null)
  return {
    hasCode: !!code,
    gutterExists: !!gutter,
    gutterTextStart: gutter?.textContent.slice(0, 20) ?? null,
    codeStart: code?.textContent.slice(0, 40) ?? null,
  }
})
console.log('IR_INFO', JSON.stringify(irInfo))
await page.screenshot({ path: `${PREFIX}-desktop-ir.png` })
console.log('DESKTOP_IR', JSON.stringify(await metrics()))

await page.setViewport({ width: 390, height: 844 })
await wait(600)
await page.screenshot({ path: `${PREFIX}-mobile.png` })
console.log('MOBILE', JSON.stringify(await metrics()))

const realErrors = errors.filter((e) => !e.includes('ERR_INTERNET_DISCONNECTED'))
console.log('PAGE_ERRORS', JSON.stringify(realErrors.slice(0, 5)))
await browser.close()
if (realErrors.length) process.exit(1)
