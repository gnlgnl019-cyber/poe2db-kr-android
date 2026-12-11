#!/usr/bin/env python3
"""poe2db 패시브 트리 데이터를 앱용으로 줄여 저장한다.

    python3 scripts/fetch_poe2_tree.py              # 1.0 자료
    python3 scripts/fetch_poe2_tree.py 0.5          # 판을 지정

결과: app/src/main/assets/poe2_tree_kr.json
      (직업·전직 이름 영문/한글, 모든 패시브 노드의 한글 이름·설명·좌표, 연결선,
       마스터리 효과)

앱은 이 파일로
  - PoB 빌드의 직업·전직을 poe2db 트리의 직업 번호로 옮기고,
  - 찍은 노드 목록을 poe2db 트리 주소(노드 배열)로 만들어 열며,
  - 앱 안의 트리 화면에 노드·연결선을 직접 그리고(찍은 노드는 황금색),
  - 패시브 탭에 한글 노드 목록을 보여 준다.

원본: https://poe2db.tw/data/passive-skill-tree/<판>/data_kr.json (영문판은 data_us.json)
      2026-12-12부터 1.0 판이 올라와 있다(0.5는 얼리액세스 마지막 판).
      1.0 자료에는 최상위 edges가 없고 노드마다 connections/out에 이웃이 적혀 있다.
캐시: .cache/tree/
"""
import json
import re
import sys
import urllib.request
from datetime import date
from pathlib import Path

from tree_icons import build as build_icons

ROOT = Path(__file__).resolve().parent.parent
CACHE = ROOT / ".cache" / "tree"
OUT = ROOT / "app" / "src" / "main" / "assets" / "poe2_tree_kr.json"
ICON_OUT = ROOT / "app" / "src" / "main" / "assets" / "tree_icons.webp"
ICON_CACHE = ROOT / ".cache" / "icons"
VERSION = sys.argv[1] if len(sys.argv) > 1 else "1.0"
URL = "https://poe2db.tw/data/passive-skill-tree/" + VERSION + "/data_{lang}.json?17"
UA = (
    "Mozilla/5.0 (Linux; Android 14; SM-S918N) AppleWebKit/537.36 "
    "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
)

PICK = re.compile(r"\[([^\]|]*)\|([^\]]*)\]")
PLAIN = re.compile(r"\[([^\]]*)\]")
TAG = re.compile(r"<[^>]+>")


def strip_markup(text):
    t = (text or "").replace("<br/>", "\n").replace("<br>", "\n")
    t = TAG.sub("", t)
    t = t.replace("&nbsp;", " ").replace("&amp;", "&").replace("&quot;", '"')
    t = PICK.sub(lambda m: (m.group(2) or m.group(1)).strip(), t)
    t = PLAIN.sub(lambda m: m.group(1).strip(), t)
    return t.strip()


def load(lang):
    CACHE.mkdir(parents=True, exist_ok=True)
    path = CACHE / f"data_{VERSION}_{lang}.json"
    if not path.exists() or path.stat().st_size < 100000:
        req = urllib.request.Request(URL.format(lang=lang), headers={"User-Agent": UA})
        with urllib.request.urlopen(req, timeout=120) as resp:
            path.write_bytes(resp.read())
    return json.loads(path.read_text(encoding="utf-8"))


def kind_of(node):
    if node.get("isJewelSocket"):
        return "j"
    if node.get("isKeystone"):
        return "k"
    if node.get("isMastery"):
        return "m"
    if node.get("isNotable"):
        return "n"
    if node.get("isAscendancyStart"):
        return "a"
    if "classStartIndex" in node:
        return "c"
    return "s"


ICON_RADIUS = {"s": 34.0, "n": 49.0, "k": 69.0, "j": 49.0, "a": 34.0, "c": 56.0, "m": 49.0}


def separate_overlaps(nodes, margin=4.0):
    """거의 같은 자리에 놓인 노드들을 조금씩 밀어 아이콘이 겹치지 않게 한다.

    1.0 트리에는 전직 노드 몇 쌍이 좌표가 1단위도 차이 나지 않게 겹쳐 있다(듀얼리스트
    전직의 '고통 속에서 벼려지다'·'무수한 질풍' 등). 사이트도 그 자리에 같이 그리지만,
    앱은 노드마다 아이콘을 넣으므로 겹치면 이웃이 가려진다. 마스터리는 일부러 노터블
    자리에 놓이는 것이라 건드리지 않는다.
    """
    for _ in range(12):
        moved = False
        for i in range(len(nodes)):
            if nodes[i][4] == "m":
                continue
            for j in range(i + 1, len(nodes)):
                if nodes[j][4] == "m":
                    continue
                dx = nodes[j][6] - nodes[i][6]
                dy = nodes[j][7] - nodes[i][7]
                gap = ICON_RADIUS.get(nodes[i][4], 34.0) + ICON_RADIUS.get(nodes[j][4], 34.0) + margin
                dist = (dx * dx + dy * dy) ** 0.5
                if dist > gap:
                    continue
                if dist < 0.5:
                    dx, dy, dist = 1.0, 0.0, 1.0
                push = (gap - dist) / 2.0
                ux, uy = dx / dist, dy / dist
                nodes[i][6] = round(nodes[i][6] - ux * push, 1)
                nodes[i][7] = round(nodes[i][7] - uy * push, 1)
                nodes[j][6] = round(nodes[j][6] + ux * push, 1)
                nodes[j][7] = round(nodes[j][7] + uy * push, 1)
                moved = True
        if not moved:
            break
    return nodes


def main():
    ko = load("kr")
    en = load("us")
    ko_nodes = ko["nodes"]
    en_nodes = en["nodes"]

    classes = []
    for i, ko_class in enumerate(ko["classes"]):
        en_class = en["classes"][i] if i < len(en["classes"]) else {}
        ko_asc = ko_class.get("ascendancies") or []
        en_asc = en_class.get("ascendancies") or []
        rows = []
        for j, asc in enumerate(ko_asc):
            en_name = en_asc[j].get("name") if j < len(en_asc) else ""
            rows.append([en_name or "", asc.get("name") or ""])
        classes.append([en_class.get("name") or ko_class.get("name") or "", ko_class.get("name") or "", rows])

    # 전직 이름(Druid1) → (직업 번호, 전직 번호). 전직 시작 노드를 찾을 때 쓴다.
    asc_index = {}
    for i, ko_class in enumerate(ko["classes"]):
        for j, asc in enumerate(ko_class.get("ascendancies") or []):
            if asc.get("id"):
                asc_index[asc["id"]] = (i, j + 1)

    # 노드 아이콘은 한 장의 스프라이트로 묶는다 (앱에서 트리를 그릴 때 잘라 쓴다).
    icon_rects = build_icons(
        [node.get("icon") for key, node in ko_nodes.items() if key != "root"],
        ICON_CACHE,
        ICON_OUT,
    )

    nodes = []
    masteries = {}
    counts = {}
    class_starts = []
    asc_starts = []
    for key, node in ko_nodes.items():
        if key == "root":
            continue
        kind = kind_of(node)
        counts[kind] = counts.get(kind, 0) + 1
        en_node = en_nodes.get(key) or {}
        stats = "\n".join(strip_markup(s) for s in (node.get("stats") or []))
        # 전직 노드가 부여하는 스킬(예: 공허의 형상)은 이름·설명·세부 수치를 함께 남긴다.
        granted = node.get("grantedSkill") or {}
        granted_name = strip_markup(granted.get("typeLine") or "")
        granted_text = strip_markup(granted.get("secDescrText") or "")
        granted_stats = []
        for tab in granted.get("gemTabs") or []:
            for page in tab.get("pages") or []:
                for line in page.get("stats") or []:
                    clean = strip_markup(line)
                    if clean and clean not in granted_stats:
                        granted_stats.append(clean)
        nodes.append([
            int(key),
            en_node.get("name") or node.get("name") or "",
            node.get("name") or en_node.get("name") or "",
            stats,
            kind,
            node.get("ascendancyName") or "",
            round(node.get("x") or 0, 1),
            round(node.get("y") or 0, 1),
            granted_name,
            granted_text,
            "\n".join(granted_stats),
            icon_rects.get(node.get("icon") or ""),
        ])
        if kind == "m" and node.get("masteryEffects"):
            rows = []
            for effect in node["masteryEffects"]:
                rows.append([
                    effect.get("effect"),
                    "\n".join(strip_markup(s) for s in (effect.get("stats") or [])),
                ])
            if rows:
                masteries[str(key)] = rows
        # 직업 시작 노드와 전직 시작 노드는 화면에서 트리 중심을 잡는 데 쓴다.
        starts = node.get("classStartIndex")
        if isinstance(starts, list):
            for index in starts:
                class_starts.append([index, int(key)])
        elif isinstance(starts, int):
            class_starts.append([starts, int(key)])
        if kind == "a":
            pair = asc_index.get(node.get("ascendancyName") or "")
            if pair:
                asc_starts.append([pair[0], pair[1], int(key)])

    # 연결선: 1.0 자료는 노드마다 out(이웃 번호)을 들고 있다. 0.5처럼 최상위 edges가
    # 있으면 그것을 먼저 쓰고, 없으면 out에서 만든다. 마스터리 노드는 사이트도 선을 긋지 않는다.
    edges = []
    seen_edges = set()

    def add_edge(a, b):
        if a == b or a == "root" or b == "root":
            return
        a, b = int(a), int(b)
        node_a, node_b = ko_nodes.get(str(a)), ko_nodes.get(str(b))
        if not node_a or not node_b:
            return
        if node_a.get("isMastery") or node_b.get("isMastery"):
            return
        pair = (a, b) if a < b else (b, a)
        if pair in seen_edges:
            return
        seen_edges.add(pair)
        edges.append([pair[0], pair[1]])

    for edge in ko.get("edges") or []:
        add_edge(str(edge.get("from")), str(edge.get("to")))
    if not edges:
        for key, node in ko_nodes.items():
            if key == "root":
                continue
            for target in node.get("out") or []:
                add_edge(key, target)

    nodes = separate_overlaps(nodes)

    # 범위는 실제 노드 좌표로 다시 잡는다. 원본 min/max에는 최근 추가된 전직 노드가 빠져 있다.
    xs = [n[6] for n in nodes]
    ys = [n[7] for n in nodes]
    bounds = [int(min(xs)) - 1, int(min(ys)) - 1, int(max(xs)) + 1, int(max(ys)) + 1]

    payload = {
        "source": "https://poe2db.tw/kr/passive-skill-tree/",
        "version": VERSION,
        "fetchedAt": date.today().isoformat(),
        "bounds": bounds,
        "classes": classes,
        "nodes": nodes,
        "edges": edges,
        "classStarts": class_starts,
        "ascStarts": asc_starts,
        "masteries": masteries,
        "icons": "tree_icons.webp",
    }
    OUT.write_text(json.dumps(payload, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    print(f"{VERSION}판 · 노드 종류 {counts}")
    print(f"연결선 {len(edges)} · 직업 시작 {len(class_starts)} · 전직 시작 {len(asc_starts)}")
    print(f"직업 {len(classes)} · 전직 {sum(len(c[2]) for c in classes)}")
    print(f"저장: {OUT} ({OUT.stat().st_size // 1024}KB) · 노드 {len(nodes)} · 마스터리 {len(masteries)}")


if __name__ == "__main__":
    sys.exit(main())
