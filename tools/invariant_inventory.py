#!/usr/bin/env python3
"""Enumerate review obligations, not proofs. Run from the repository root."""
from pathlib import Path
import re

base = Path('app/src/main/java')
patterns = {
    '前置条件/失败分支': r'\b(?:require|check|error|checkNotNull|requireNotNull)\s*\(',
    '非空断言': r'!!',
    '范围前提': r'\.coerceIn\(',
    '索引前提': r'\[[A-Za-z_]\w*(?:\s*[+\-]\s*\d+)?\]',
    '主线程/线程切换': r'@MainThread|withContext\(Dispatchers\.',
    '资源生命周期': r'DisposableEffect\(|onDispose\s*\{|\.recycle\(\)|\.release\(\)',
    '协程所有权': r'CoroutineScope\(|SupervisorJob\(',
}
rows = []
for path in sorted(base.rglob('*.kt')):
    for number, line in enumerate(path.read_text().splitlines(), 1):
        for kind, pattern in patterns.items():
            if re.search(pattern, line) and not line.lstrip().startswith('//'):
                code = line.strip().replace('|', '\\|').replace('`', '\\`')
                rows.append(f'| {path.as_posix()}:{number} | {kind} | `{code}` |')
Path('docs/round9/invariant-sites.md').write_text('''# 静态不变量核查点（第九轮）

由 tools/invariant_inventory.py 生成。每行是一个需要证明或搜索反例的代码位置，不等于已证明。语义不变量无法靠正则完备枚举；分类证明与局限见 invariants.md。生成后修改文件须重新运行。

| 位置 | 条件类型 | 对应保障或依赖 |
|---|---|---|
''' + '\n'.join(rows) + '\n')
print(f'{len(list(base.rglob("*.kt")))} Kotlin files; {len(rows)} review sites')
