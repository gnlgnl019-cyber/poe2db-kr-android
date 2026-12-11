#!/usr/bin/env python3
"""strings.xml(한국어)에서 키 차례를 읽어 언어별 strings.xml을 만든다.

번역문은 scripts/i18n_<tag>.json 에 키 → 글 로 적어 둔다. 빠진 키나 서식이
맞지 않는 값이 있으면 그대로 알려 준다.
"""
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
BASE = ROOT / "app/src/main/res/values/strings.xml"
LANGS = ["en", "ja", "zh"]
SPEC = re.compile(r"%(?:\d+\$)?[@a-zA-Z]")

base_xml = BASE.read_text(encoding="utf-8")
base_items = re.findall(r'<string name="([^"]+)">(.*?)</string>', base_xml, re.S)


def specs(text: str):
    return sorted(SPEC.findall(text.replace("%%", "")))


def escape(text: str) -> str:
    text = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    text = text.replace('"', '\\"').replace("'", "\\'")
    return text.replace("\n", "\\n")


def unescape(text: str) -> str:
    return (
        text.replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&amp;", "&")
        .replace("\\n", "\n")
        .replace('\\"', '"')
    )


problems = []
for tag in LANGS:
    data = json.loads((ROOT / f"scripts/i18n_{tag}.json").read_text(encoding="utf-8"))
    missing = [key for key, _ in base_items if key not in data]
    extra = [key for key in data if key not in dict(base_items)]
    for key, raw in base_items:
        got = data.get(key)
        if got is None:
            continue
        want_spec = specs(unescape(raw))
        got_spec = specs(got)
        if want_spec != got_spec:
            problems.append(f"{tag}:{key} 서식 {want_spec} != {got_spec}")
    if missing:
        problems.append(f"{tag}: 빠진 키 {missing}")
    if extra:
        problems.append(f"{tag}: 남는 키 {extra}")

    out = ['<?xml version="1.0" encoding="utf-8"?>', "<resources>"]
    for key, raw in base_items:
        text = data.get(key)
        if text is None:
            text = unescape(raw)
        out.append(f'    <string name="{key}">{escape(text)}</string>')
    out.append("</resources>")
    target = ROOT / f"app/src/main/res/values-{tag}/strings.xml"
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text("\n".join(out) + "\n", encoding="utf-8")
    print(f"{tag}: {len(base_items)}개 · 누락 {len(missing)}")

if problems:
    print("\n".join(problems))
    sys.exit(1)
print("서식·키 확인 통과")
