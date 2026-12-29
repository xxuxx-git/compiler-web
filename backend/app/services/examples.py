"""内置示例：从 examples/ 目录读取，保证与离线 CLI 使用的样例一致。"""
from __future__ import annotations

from pathlib import Path

from app.core.config import ROOT
from app.models.schemas import ExampleItem

EXAMPLES_DIR = ROOT / "examples"

TITLES = {
    "01-constant": "① 常数 int main(){ 9; }",
    "02-addsub": "② 加减 return 2+8",
    "03-undeclared-assign": "③ 未声明变量赋值",
    "04-arith": "④ 四则运算与括号",
    "05-calls": "⑤ 多函数调用 add / greet / main",
    "06-if": "⑥ if/else 分支（CFG 带 T/F）",
    "07-callgraph": "⑦ void 函数调用图",
    "08-error-syntax": "⑧ 语法错误（缺分号）",
    "09-error-semantic": "⑨ 语义错误",
}


def load_examples() -> list[ExampleItem]:
    items: list[ExampleItem] = []
    if not EXAMPLES_DIR.is_dir():
        return items
    for p in sorted(EXAMPLES_DIR.glob("*.txt")):
        items.append(ExampleItem(
            id=p.stem,
            title=TITLES.get(p.stem, p.stem),
            source=p.read_text(encoding="utf-8"),
        ))
    return items
