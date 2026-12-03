#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""双语层漂移校验（scripts / scripts-zh-CN）。

背景
----
服务端按“语言覆盖层”加载资源：
  - 脚本：先找 scripts-<lang>/，找不到再回退 scripts/；
  - WZ：只保留 wz/ 基础层，内容以客户端 WZ 为准（wz-zh-CN 已废弃删除）。

脚本两套内容同时维护时，最容易出问题的是：英文（基础层）改了，中文（覆盖层）没跟上。
本工具用“基线哈希”检测这种漂移。

用法
----
  python tools/check_i18n_drift.py            # 校验（CI/提交前）
  python tools/check_i18n_drift.py --staged   # 只校验暂存区：成对文件必须同批提交
  python tools/check_i18n_drift.py --init     # 生成或刷新基线（人工确认后执行）
  python tools/check_i18n_drift.py --json     # 输出机器可读结果

规则
----
  * 同名文件（pair）：基础层与覆盖层的规范化哈希都记录在基线里。
      - 基础层变了、覆盖层没变  -> DRIFT（错误，需同步翻译）
      - 两层都变 / 仅覆盖层变      -> OK
      - 基线里没有的新 pair        -> NEW_PAIR（提示复核）
  * 仅覆盖层存在（中文独有）：允许；相对基线新增的会列为 NEW_ZH_ONLY（提示）。
  * 仅基础层存在：
      - scripts：MISSING_TRANSLATION（错误；中文脚本应为全量超集）
  * 暂存了某一层文件、却漏暂存其同名伙伴 -> MISSING_COUNTERPART（错误）。

退出码：0 正常；1 存在错误（DRIFT / MISSING_TRANSLATION / MISSING_COUNTERPART）。
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
import subprocess
import sys
from datetime import datetime, timezone
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[1]
SERVER_ROOT = REPO_ROOT / "gms-server"
BASELINE = Path(__file__).resolve().parent / "i18n_baseline.json"

SCOPES = {
    "scripts": {
        "base": SERVER_ROOT / "scripts",
        "localized": SERVER_ROOT / "scripts-zh-CN",
        "suffix": ".js",
    },
}

# 暂存区成对校验：(路径前缀, 对应层前缀)
PAIRS = [
    ("gms-server/scripts/", "gms-server/scripts-zh-CN/"),
    ("gms-server/scripts-zh-CN/", "gms-server/scripts/"),
]


def iter_files(root: Path, suffix: str):
    if not root.is_dir():
        return
    for dp, dns, fns in os.walk(root):
        dns[:] = sorted(d for d in dns if not d.startswith("."))
        for fn in sorted(fns):
            if fn.startswith(".") or not fn.lower().endswith(suffix):
                continue
            p = Path(dp) / fn
            yield p.relative_to(root).as_posix(), p


def hash_script(path: Path) -> str:
    """脚本按行规范化（CRLF/CR -> LF、去行尾空白），避免格式差异误报。"""
    raw = path.read_bytes()
    try:
        text = raw.decode("utf-8-sig")
    except UnicodeDecodeError:
        return "raw:" + hashlib.sha1(raw).hexdigest()
    text = text.replace("\r\n", "\n").replace("\r", "\n")
    text = "\n".join(line.rstrip() for line in text.split("\n"))
    return hashlib.sha1(text.encode("utf-8")).hexdigest()


def scan(scope_cfg):
    base_files = dict(iter_files(scope_cfg["base"], scope_cfg["suffix"]))
    zh_files = dict(iter_files(scope_cfg["localized"], scope_cfg["suffix"]))
    return base_files, zh_files


def canonical_hash(kind: str, path: Path):
    return hash_script(path), True


def build_baseline(data, max_details):
    result = {}
    for kind, cfg in SCOPES.items():
        base, zh = scan(cfg)
        pairs = {}
        for rel in sorted(set(base) & set(zh)):
            bh, _ = canonical_hash(kind, base[rel])
            zh_h, _ = canonical_hash(kind, zh[rel])
            pairs[rel] = [bh, zh_h]
        zh_only = sorted(set(zh) - set(base))
        base_only = sorted(set(base) - set(zh))
        result[kind] = {"pairs": pairs, "zh_only": zh_only}
        print(f"{kind}: pairs={len(pairs)} zh_only={len(zh_only)} base_only={len(base_only)}")
    out = {"version": 1, "generated_at": datetime.now(timezone.utc).isoformat(), **result}
    BASELINE.write_text(json.dumps(out, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
    print(f"baseline written: {BASELINE}")
    return 0


def check_staged():
    """暂存区成对校验：暂存了某层文件，就要求同名伙伴也在本次暂存中。"""
    proc = subprocess.run(
        ["git", "-c", "core.quotePath=false", "diff", "--cached", "--name-only", "-z", "--diff-filter=ACMRD"],
        cwd=REPO_ROOT,
        capture_output=True,
    )
    if proc.returncode != 0:
        print(f"[i18n] 无法读取暂存区：{proc.stderr.decode('utf-8', 'replace').strip()}")
        return 0
    staged = [p for p in proc.stdout.decode("utf-8", "replace").split("\0") if p]
    staged_set = set(staged)

    problems = []
    for path in staged:
        for src, dst in PAIRS:
            if not path.startswith(src):
                continue
            partner = dst + path[len(src):]
            # 只有伙伴确实存在时才要求同批提交；基础层独有的未翻译文件不受约束
            if (REPO_ROOT / partner).exists() and partner not in staged_set:
                problems.append((path, partner))
            break

    if problems:
        print("[ERROR] MISSING_COUNTERPART（成对资源未一起提交）:")
        for a, b in problems[:50]:
            print(f"    {a}  <->  {b}")
        if len(problems) > 50:
            print(f"    ... 其余 {len(problems) - 50} 个")
        return 1
    return 0


def load_baseline():
    if not BASELINE.exists():
        print(f"基线不存在：{BASELINE}\n请先运行 --init（人工确认当前双语状态后）。")
        raise SystemExit(2)
    return json.loads(BASELINE.read_text(encoding="utf-8"))


def check(max_details: int, as_json: bool):
    baseline = load_baseline()
    report = {}
    has_error = False
    for kind, cfg in SCOPES.items():
        base, zh = scan(cfg)
        old = baseline.get(kind, {})
        old_pairs = old.get("pairs", {})
        old_zh_only = set(old.get("zh_only", []))
        pairs = set(base) & set(zh)
        zh_only = set(zh) - set(base)
        base_only = set(base) - set(zh)

        drift, new_pair, changed_both, zh_changed = [], [], [], []
        for rel in sorted(pairs):
            bh, _ = canonical_hash(kind, base[rel])
            zh_h, _ = canonical_hash(kind, zh[rel])
            rec = old_pairs.get(rel)
            if rec is None:
                new_pair.append(rel)
                continue
            old_b, old_zh = rec
            b_changed, zh_d = bh != old_b, zh_h != old_zh
            if b_changed and not zh_d:
                drift.append(rel)
            elif b_changed and zh_d:
                changed_both.append(rel)
            elif zh_d:
                zh_changed.append(rel)

        removed = sorted(set(old_pairs) - pairs)
        new_zh_only = sorted(zh_only - old_zh_only)
        missing = sorted(base_only) if kind == "scripts" else []

        if drift or missing:
            has_error = True

        report[kind] = {
            "pairs": len(pairs),
            "zh_only": len(zh_only),
            "base_only": len(base_only),
            "drift": drift,
            "missing_translation": missing,
            "new_pair": new_pair,
            "removed_pair": removed,
            "new_zh_only": new_zh_only,
            "changed_both": len(changed_both),
            "zh_changed": len(zh_changed),
        }

    if as_json:
        print(json.dumps({"ok": not has_error, "scopes": report}, ensure_ascii=False, indent=2))
        return 1 if has_error else 0

    for kind, r in report.items():
        print(f"\n== {kind} ==")
        print(f"pairs={r['pairs']} zh_only={r['zh_only']} base_only={r['base_only']}")
        print(f"两层同步={r['changed_both']} 仅中文更新={r['zh_changed']} 新增pair={len(r['new_pair'])} 移除pair={len(r['removed_pair'])}")
        for label, key, level in [
            ("DRIFT（基础层改了、中文未同步）", "drift", "ERROR"),
            ("MISSING_TRANSLATION（基础层有、中文缺）", "missing_translation", "ERROR"),
            ("NEW_PAIR（新出现的同名对，需复核）", "new_pair", "WARN"),
            ("REMOVED_PAIR（基线中有、当前已删）", "removed_pair", "WARN"),
            ("NEW_ZH_ONLY（新增中文独有文件）", "new_zh_only", "WARN"),
        ]:
            items = r[key]
            if not items:
                continue
            print(f"[{level}] {label}: {len(items)}")
            for p in items[:max_details]:
                print(f"    {p}")
            if len(items) > max_details:
                print(f"    ... 其余 {len(items) - max_details} 个")

    print("\n结果：" + ("发现需处理的问题。" if has_error else "双语层无漂移。"))
    return 1 if has_error else 0


def main():
    ap = argparse.ArgumentParser(description="双语层漂移校验")
    ap.add_argument("--init", action="store_true", help="生成/刷新基线")
    ap.add_argument("--staged", action="store_true", help="只校验暂存区成对关系")
    ap.add_argument("--json", action="store_true", help="输出 JSON")
    ap.add_argument("--max-details", type=int, default=20, help="每类最多列出的明细数")
    args = ap.parse_args()

    if not SERVER_ROOT.is_dir():
        print(f"找不到 gms-server 目录：{SERVER_ROOT}")
        return 2
    if args.init:
        return build_baseline(None, args.max_details)
    if args.staged:
        return check_staged()
    return check(args.max_details, args.json)


if __name__ == "__main__":
    sys.exit(main())
