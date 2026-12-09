#!/usr/bin/env python3
"""선우휘님이 준 스킬 461종 표의 `사용 무기` 열을 앱의 무기 요구 표(`SkillWeaponNeeds.kt`)로 옮긴다.

표의 `사용 무기` 열은 그 스킬이 인게임에서 쓸 수 있는 무기를 적은 것이다.
(`SkillProfiles.weapon` 은 손에 드는 무기 — 연출용이라 주문은 지팡이를 든다. 둘은 다르다.)

    python3 scripts/apply_weapon_needs.py            # 표 갱신 + 요약
    python3 scripts/apply_weapon_needs.py --check    # 고치지 않고 어긋난 자리만
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
TSV = ROOT / "app/src/test/resources/skill-gems-461.tsv"
NEEDS = ROOT / "app/src/main/java/com/sunuhwi/poe2dbkr/SkillWeaponNeeds.kt"

BEGIN = "    // BEGIN NEEDS — scripts/apply_weapon_needs.py 가 다시 쓴다"
END = "    // END NEEDS"

# ---------------------------------------------------------------- 표의 사용 무기 → 요구 무기

# 값이 비어 있으면 무기를 가리지 않는다(FREE).
FREE: tuple = ()

NEED: dict[str, tuple] = {
    # 공격 무기 — 그 무기군에서만 나간다
    "활": (("BOW", "ANY"),),
    "쇠뇌": (("CROSSBOW", "ANY"),),
    "창": (("SPEAR", "ANY"),),
    "육척봉": (("QUARTERSTAFF", "ANY"),),
    "철퇴(한손·양손)": (("MACE", "ANY"),),
    "한손 철퇴": (("MACE", "ONE"),),
    "양손 철퇴": (("MACE", "TWO"),),
    "단검": (("DAGGER", "ANY"),),
    "쌍단검 / 단검·패링 방패": (("DAGGER", "ANY"), ("SHIELD", "ANY")),
    "검(한손·양손)": (("SWORD", "ANY"),),
    "양손 검": (("SWORD", "TWO"),),
    "양손 검 / 쌍검": (("SWORD", "ANY"),),
    "한손 도끼": (("AXE", "ONE"),),
    "방어도 있는 방패": (("SHIELD", "ANY"),),
    "방패": (("SHIELD", "ANY"),),
    "버클러": (("SHIELD", "ANY"),),
    "클로": (("CLAW", "ANY"),),
    "도리깨": (("FLAIL", "ANY"),),
    "마법봉": (("WAND", "ANY"),),
    "비무장": (("NONE", "ANY"),),
    # 부적은 보조 아이템이라 무기를 가리지 않는다 (형태 변환은 야수 몸으로 싸운다).
    "부적": FREE,
    # 두 무기 중 하나
    "활 / 창": (("BOW", "ANY"), ("SPEAR", "ANY")),
    "활 / 쇠뇌 / 창": (("BOW", "ANY"), ("CROSSBOW", "ANY"), ("SPEAR", "ANY")),
    # 무기 무관
    "무기 무관": FREE,
    "무기 무관(주문)": FREE,
    "무기 무관(소환)": FREE,
    "무기 무관(버프형)": FREE,
    "무기 무관(명령)": FREE,
    "무기 무관(덫)": FREE,
    "무기 무관(징표)": FREE,
    "무기 무관(함성)": FREE,
    "무기 무관(깃발)": FREE,
    "무기 무관(형태 변환)": FREE,
    "모든 무도 무기": FREE,
    "모든 무도 무기·비무장": FREE,
    "무도 무기(부적 제외)": FREE,
    "근접 무도 무기": FREE,
    "근접 무도 무기·비무장": FREE,
    "근접 무도 무기(부적 제외)": FREE,
}

# poe2db 는 같은 이름의 기본 공격을 한손·양손 변형으로 따로 두고 있다 (예: Mace Strike 의
# 요구 사항이 '한손 철퇴', '한손 철퇴·양손 철퇴', '양손 철퇴' 세 가지). 그래서 이 셋은 어느 쪽 무기로도 쓴다.
HAND_OVERRIDE: dict[str, tuple] = {
    "mace strike": (("MACE", "ANY"),),
    "sword slash": (("SWORD", "ANY"),),
    "axe slash": (("AXE", "ANY"),),
}

TYPE_ORDER = [
    "BOW", "CROSSBOW", "SPEAR", "QUARTERSTAFF", "MACE", "SWORD", "AXE", "CLAW", "FLAIL",
    "DAGGER", "WAND", "SHIELD", "NONE",
]

HANDS_KOTLIN = {"ANY": "Handedness.ANY", "ONE": "Handedness.ONE", "TWO": "Handedness.TWO"}


def read_tsv(path: Path) -> list[dict]:
    rows = []
    with path.open(encoding="utf-8") as f:
        f.readline()
        for line in f:
            parts = line.rstrip("\n").split("\t")
            if len(parts) < 7 or not parts[0].strip():
                continue
            m = re.search(r"\((.*)\)\s*$", parts[1])
            rows.append(
                {
                    "ko": parts[1][: m.start()].strip() if m else parts[1].strip(),
                    "en": m.group(1).strip() if m else "",
                    "weapon": parts[2].strip(),
                }
            )
    return rows


def need_of(row: dict) -> tuple:
    en = row["en"].lower()
    if en in HAND_OVERRIDE:
        return HAND_OVERRIDE[en]
    if row["weapon"] not in NEED:
        raise SystemExit(f"사용 무기를 모르는 라벨: {row['ko']} / {row['weapon']!r}")
    return NEED[row["weapon"]]


def need_expr(need: tuple) -> str:
    if not need:
        return "UNRESTRICTED"
    args = ", ".join(
        f"WeaponRule(WeaponVisualType.{t})" if h == "ANY"
        else f"WeaponRule(WeaponVisualType.{t}, {HANDS_KOTLIN[h]})"
        for t, h in need
    )
    return f"need({args})"


def group_title(need: tuple) -> str:
    if not need:
        return "무기를 가리지 않는다 — 주문·소환·버프·함성·징표·덫·형태 변환(부적)·발동"
    names = []
    for t, h in need:
        ko = {
            "BOW": "활", "CROSSBOW": "쇠뇌", "SPEAR": "창", "QUARTERSTAFF": "육척봉",
            "MACE": "철퇴", "SWORD": "검", "AXE": "도끼", "CLAW": "클로", "FLAIL": "도리깨",
            "DAGGER": "단검", "WAND": "마법봉", "SHIELD": "방패", "NONE": "맨손",
        }[t]
        if h == "ONE":
            ko = "한손 " + ko
        elif h == "TWO":
            ko = "양손 " + ko
        names.append(ko)
    return "·".join(names) + " 만"


def wrap(names: list[str], indent: str, width: int = 108) -> list[str]:
    """이름들을 한 줄에 여러 개씩, 너무 길지 않게 접어 쓴다."""
    lines, line = [], indent
    for i, name in enumerate(names):
        piece = f'"{name}"' + (", " if i < len(names) - 1 else "")
        if len(line) + len(piece) > width and line.strip():
            lines.append(line.rstrip())
            line = indent
        line += piece
    if line.strip():
        lines.append(line.rstrip())
    return lines


def build_block(rows: list[dict]) -> tuple[str, dict]:
    groups: dict[tuple, list[str]] = {}
    for row in rows:
        groups.setdefault(need_of(row), []).append(row["en"])

    ordered = [()] + sorted(
        [g for g in groups if g],
        key=lambda g: [(TYPE_ORDER.index(t), h) for t, h in g],
    )
    lines = [BEGIN, "    private val GROUPS: List<Pair<SkillWeaponNeed, List<String>>> = listOf("]
    for need in ordered:
        names = sorted(groups.get(need, []))
        lines.append(f"        // {group_title(need)} ({len(names)}종)")
        lines.append(f"        {need_expr(need)} to listOf(")
        lines.extend(wrap(names, " " * 12))
        lines.append("        ),")
    lines.append("    )")
    lines.append(END)
    counts = {need_expr(g): len(v) for g, v in groups.items()}
    return "\n".join(lines), counts


def main(argv: list[str]) -> int:
    check = "--check" in argv
    rows = read_tsv(TSV)
    block, counts = build_block(rows)
    src = NEEDS.read_text(encoding="utf-8")
    start = src.index(BEGIN)
    end = src.index(END) + len(END)
    new = src[:start] + block + src[end:]

    print(f"[표] 스킬 {len(rows)}행")
    for expr, count in sorted(counts.items(), key=lambda kv: -kv[1]):
        print(f"    {count:>4}  {expr}")

    if check:
        same = new == src
        print("[검사] 표와 앱 표가 같다" if same else "[검사] 표와 앱 표가 다르다 — 스크립트를 다시 돌려라")
        return 0 if same else 1

    NEEDS.write_text(new, encoding="utf-8")
    print(f"[쓰기] {NEEDS.relative_to(ROOT)}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
