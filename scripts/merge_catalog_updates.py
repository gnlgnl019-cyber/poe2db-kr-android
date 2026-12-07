#!/usr/bin/env python3
"""poe2db.tw/kr에서 확인한 최신 차이를 앱 카탈로그(poe2db_kr.json)에 반영한다.

    python3 scripts/merge_catalog_updates.py

하는 일
  1) 1.0(Conquerors of Wraeclast) 자료 — scripts/poe2_1_0_kr.json의 스킬 젬·보조 젬·유니크·화폐
  2) 0.5.5에서 이름과 효과가 바뀐 보조 젬 '재빠른 성장'
  3) 0.5.5 유니크 페이지에 새로 올라온 '무너진 대형'
  4) 예전에 통계 이름이 유니크로 잘못 들어간 항목 정리
  5) 총 개수·수집 시각 갱신
"""

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
ASSET = ROOT / "app" / "src" / "main" / "assets" / "poe2db_kr.json"
EXTRA = ROOT / "scripts" / "poe2_1_0_kr.json"
I18N = ROOT / "app" / "src" / "main" / "assets" / "poe2_kr_i18n.json"

# 통계·키워드 이름이 유니크로 잘못 들어간 항목 (아이콘도 없다)
JUNK_UNIQUES = [
    "방어도", "지능", "에너지 보호막", "정확도", "화염", "아이템 희귀도", "플라스크", "주문",
    "낮은 생명력", "호신부", "냉각", "물리", "충전", "회피", "능력치", "영혼 핵", "추가", "타락한",
]

# 0.5.5에서 '가속된 성장'이 '재빠른 성장'으로 바뀌며 효과도 달라졌다 (poe2db /kr/Accelerated_Growth)
GROWTH_SUPPORT = {
    "name": "재빠른 성장",
    "nameEn": "Accelerated Growth",
    "cat": "support_gem",
    "catLabel": "보조 젬",
    "tags": ["보조", "주문", "효과 범위", "발동", "식물"],
    "summary": "식물 스킬에 적용되어, 과성장한 식물이 잠시 뒤 폭발하는 꽃을 터뜨리게 합니다.",
    "meta": "보조 · 유형: 가속된 성장 · 등급: 2",
    "stats": [
        "자라나서 폭발하는 무성한 꽃을 생성",
        "(4—111)~(6—167) 물리 피해 · 폭발 반경 1.8미터",
        "1.2초 뒤 폭발 발생",
    ],
    "icon": "https://cdn.poe2db.tw/image/Art/2DItems/Gems/New/NewSupport/AcceleratedGrowth.webp",
    "url": "https://poe2db.tw/kr/Accelerated_Growth",
}

# 0.5.5 유니크 페이지에 새로 올라온 방어구 (1.0 발표 유니크)
FALLEN_FORMATION = {
    "name": "무너진 대형",
    "nameEn": "The Fallen Formation",
    "cat": "unique",
    "catLabel": "유니크 아이템",
    "tags": ["1.0", "방어구 고유"],
    "summary": "갑옷 · 방어도와 회피가 함께 붙는 판금 사슬 갑옷",
    "meta": "판금 사슬 갑옷",
    "stats": [
        "방어도 및 회피 (100—200)% 증가",
        "정신력 +60 · 힘·민첩 +(20—30)",
        "접근한 아군이 장비한 방어구의 방어도·회피 22%를 얻음",
        "끝나지 않는 유산 19레벨 부여",
    ],
    "icon": "https://web.poecdn.com/protected/image/poe2/announcements/conquerors/items/TheFallenFormation.png",
    "url": "https://poe2db.tw/kr/The_Fallen_Formation",
}


def update_dictionary(entries: list[dict]) -> tuple[int, int]:
    """영문 이름 → 한글 이름 사전(poe2_kr_i18n.json)에 새 자료를 넣는다.

    시세·PoB 화면은 영문 이름으로 들어오므로, 새 젬·유니크가 한글로 보이려면
    이 사전에 있어야 한다. 이미 있는 이름은 그대로 둔다.
    """
    data = json.loads(I18N.read_text(encoding="utf-8"))
    gems = data.setdefault("gems", [])
    names = data.setdefault("names", [])
    gem_index = {row[0].lower(): row for row in gems if row}
    name_index = {row[0].lower(): row for row in names if row}
    added_gems = 0
    added_names = 0
    for entry in entries:
        en = (entry.get("nameEn") or "").strip()
        ko = (entry.get("name") or "").strip()
        if not en or not ko or en.lower() == ko.lower():
            continue
        if entry["cat"] in ("skill_gem", "support_gem"):
            row = gem_index.get(en.lower())
            if row is None:
                row = [en, ko]
                gems.append(row)
                gem_index[en.lower()] = row
                added_gems += 1
            else:
                # 카탈로그 이름과 사전이 어긋나면 카탈로그 쪽을 따른다
                row[1] = ko
        row = name_index.get(en.lower())
        if row is None:
            row = [en, ko]
            names.append(row)
            name_index[en.lower()] = row
            added_names += 1
        else:
            row[1] = ko
    gems.sort(key=lambda row: row[0].lower())
    names.sort(key=lambda row: row[0].lower())
    # 0.5.5에서 한글 이름이 바뀐 보조 젬
    renames = {"accelerated growth": "재빠른 성장"}
    for row in gems:
        new = renames.get(row[0].lower())
        if new:
            row[1] = new
    for row in names:
        new = renames.get(row[0].lower())
        if new:
            row[1] = new
    data["fetchedAt"] = "2026-12-08"
    I18N.write_text(json.dumps(data, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8")
    return added_gems, added_names


def main() -> None:
    data = json.loads(ASSET.read_text(encoding="utf-8"))
    items = data["items"]

    # 1) 잘못 들어간 유니크 정리
    before = len(items)
    items = [
        item for item in items
        if not (item["cat"] == "unique" and item["name"] in JUNK_UNIQUES)
    ]
    removed = before - len(items)

    # 2) 0.5.5 보조 젬 이름·효과 갱신
    renamed = 0
    for item in items:
        if item["cat"] == "support_gem" and item["name"] == "가속된 성장":
            item.clear()
            item.update(GROWTH_SUPPORT)
            renamed += 1
    if renamed == 0 and not any(i["url"] == GROWTH_SUPPORT["url"] for i in items):
        items.append(dict(GROWTH_SUPPORT))

    # 3) 1.0 자료 + 0.5.5 유니크
    """같은 주소를 쓰는 다른 종류의 항목이 있다.

    예를 들어 '위협'(Intimidate)은 키워드와 스킬 젬에, '파편 덫'은 덫 무기와 스킬 젬에
    같은 주소로 올라와 있다. 그래서 주소만 보고 덮어쓰면 다른 탭의 항목이 사라진다.
    종류와 주소를 함께 보고 맞춘다.
    """
    extra = json.loads(EXTRA.read_text(encoding="utf-8"))["entries"]
    added = 0
    updated = 0
    by_url = {(item["cat"], item["url"]): item for item in items}
    by_key = {(item["cat"], item["nameEn"].lower()): item for item in items if item["nameEn"]}
    for entry in extra + [FALLEN_FORMATION]:
        same = by_url.get((entry["cat"], entry["url"]))
        if same is None:
            same = by_key.get((entry["cat"], (entry["nameEn"] or "").lower()))
        if same is None:
            items.append(dict(entry))
            added += 1
        else:
            same.update(entry)
            updated += 1

    # 4) 합계·수집 시각
    data["items"] = items
    data["total"] = len(items)
    counts = {}
    for item in items:
        counts[item["catLabel"]] = counts.get(item["catLabel"], 0) + 1
    data["counts"] = counts
    data["fetchedAt"] = "2026-12-08"
    data["source"] = "https://poe2db.tw/kr/ · 1.0 Conquerors of Wraeclast"

    ASSET.write_text(json.dumps(data, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8")
    added_gems, added_names = update_dictionary(extra + [FALLEN_FORMATION])
    print(f"정리 {removed}건 · 이름 갱신 {renamed}건 · 추가 {added}건 · 갱신 {updated}건")
    print(f"사전: 젬 {added_gems}건 · 이름 {added_names}건 추가")
    print(f"전체 {data['total']}건")
    for label, count in sorted(counts.items(), key=lambda kv: -kv[1]):
        print(f"  {label}: {count}")


if __name__ == "__main__":
    main()
