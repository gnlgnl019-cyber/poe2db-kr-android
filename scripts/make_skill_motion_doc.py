#!/usr/bin/env python3
"""461종 표와 앱 표를 사람이 읽는 문서로 뽑는다.

`app/src/test/resources/skill-gems-461.tsv`(선우휘님이 준 표)와
`SkillProfiles.kt`의 GEMS 표, `SkillGemEffects.kt`의 효과 표를 읽어
`docs/skill-motions.md`에 스킬별 사용 무기·동작·속성·효과를 적는다.

    python3 scripts/make_skill_motion_doc.py
"""
import re
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
TSV = ROOT / "app/src/test/resources/skill-gems-461.tsv"
PROFILES = ROOT / "app/src/main/java/com/sunuhwi/poe2dbkr/SkillProfiles.kt"
MOTIONS = ROOT / "app/src/main/java/com/sunuhwi/poe2dbkr/SkillMotions.kt"
EFFECTS = ROOT / "app/src/main/java/com/sunuhwi/poe2dbkr/SkillGemEffects.kt"
OUT = ROOT / "docs/skill-motions.md"

ELEMENT_KO = {"PHYSICAL": "물리", "FIRE": "화염", "COLD": "냉기", "LIGHTNING": "번개", "CHAOS": "카오스"}
WEAPON_KO = {
    "BOW": "활", "CROSSBOW": "쇠뇌", "STAFF": "지팡이", "WAND": "마법봉", "SCEPTRE": "부적",
    "QUARTERSTAFF": "육척봉", "SPEAR": "창", "SWORD": "검", "AXE": "도끼", "MACE": "철퇴",
    "DAGGER": "단검", "CLAW": "클로", "FLAIL": "도리깨", "SHIELD": "방패", "NONE": "맨손",
}


def motion_labels() -> dict[str, str]:
    src = MOTIONS.read_text(encoding="utf-8")
    return dict(re.findall(r"^\s{4}([A-Z_]+)\(\"([^\"]+)\"\)", src, re.M))


def sheet() -> list[dict]:
    rows = []
    for line in TSV.read_text(encoding="utf-8").splitlines()[1:]:
        p = line.split("\t")
        if len(p) < 7 or not p[0].strip():
            continue
        name = p[1]
        open_ = name.rfind("(")
        close = name.rfind(")")
        rows.append(
            {
                "no": p[0].strip(),
                "ko": name[:open_].strip() if open_ >= 0 else name.strip(),
                "en": name[open_ + 1 : close].strip() if open_ >= 0 else "",
                "weapon": p[2].strip(),
                "type": p[3].strip(),
                "element": p[4].strip(),
                "motion": p[5].strip(),
                "effect": p[6].strip(),
            }
        )
    return rows


def app_table() -> dict[str, dict]:
    src = PROFILES.read_text(encoding="utf-8")
    out = {}
    for m in re.finditer(
        r'SkillProfile\("([^"]*)",\s*"([^"]*)",\s*SkillElement\.(\w+),\s*SkillForm\.(\w+),\s*'
        r'WeaponVisualType\.(\w+),\s*(null|"[^"]*"),\s*SkillMotion\.(\w+)(?:,\s*BeastForm\.(\w+))?\)',
        src,
    ):
        out[m.group(1)] = {
            "element": m.group(3),
            "form": m.group(4),
            "weapon": m.group(5),
            "minion": m.group(6),
            "motion": m.group(7),
        }
    return out


def effect_table() -> dict[str, list[str]]:
    src = EFFECTS.read_text(encoding="utf-8")
    names = {
        "shock": "감전", "freeze": "동결", "ignite": "점화", "poison": "중독", "bleed": "출혈",
        "pin": "고정", "armourBreak": "방어구 파괴", "knockback": "밀어내기", "stun": "기절",
        "slow": "감속", "curse": "저주", "mark": "징표", "spread": "전염", "hexblast": "사술 폭발",
        "remnant": "잔류물", "offering": "공물", "corpse": "시신", "cull": "마무리",
    }
    out = {}
    for m in re.finditer(r'"(.*?)" to SkillEffectSpec\(([^)]*)\),', src):
        tags = [names[k] for k in names if re.search(rf"\b{k} = true", m.group(2))]
        if tags:
            out[m.group(1)] = tags
    return out


def main() -> None:
    labels = motion_labels()
    rows = sheet()
    table = app_table()
    effects = effect_table()
    missing = [r["ko"] for r in rows if r["ko"] not in table]
    if missing:
        raise SystemExit(f"앱 표에 없는 스킬: {missing}")

    by_element = Counter(app_table()[r["ko"]]["element"] for r in rows)
    by_weapon = Counter(table[r["ko"]]["weapon"] for r in rows)
    by_motion = Counter(table[r["ko"]]["motion"] for r in rows)

    lines = [
        "# 스킬 젬 461종 사용 무기·동작·효과 전수표",
        "",
        "`app/src/test/resources/skill-gems-461.tsv`(선우휘님이 준 스킬 표)를 그대로 앱에 옮긴 결과다.",
        "표의 **사용 무기**가 손에 드는 무기(`WeaponVisualType`)가 되고, **스킬 사용 모션**이 그 스킬만의",
        "동작(`SkillMotion`)이 되며, **효과** 열의 상태이상·고정·방어구 파괴·밀어내기·마무리가",
        "전투(`BattleSim`)에서 실제로 걸린다.",
        "",
        "- 표를 앱 코드로 옮기는 곳: `scripts/apply_skill_tsv.py` (`SkillProfiles.kt`의 GEMS, `SkillGemEffects.kt`)",
        "- 전수 검증: `SkillTsvParityTest` — 461행의 무기·모션·속성·효과가 앱 표와 모두 같은지 보고,",
        "  대표 스킬을 실제 전투에 돌려 고정·방어구 파괴·중독·출혈이 걸리는지 확인한다.",
        "",
        "## 분포",
        "",
        "| 속성 | 스킬 수 |",
        "|---|---|",
    ]
    for el, n in by_element.most_common():
        lines.append(f"| {ELEMENT_KO.get(el, el)} | {n} |")
    lines += ["", "| 사용 무기 | 스킬 수 |", "|---|---|"]
    for w, n in by_weapon.most_common():
        lines.append(f"| {WEAPON_KO.get(w, w)} | {n} |")
    lines += ["", "| 동작 | 스킬 수 |", "|---|---|"]
    for m, n in by_motion.most_common():
        lines.append(f"| {labels.get(m, m)} | {n} |")

    lines += [
        "",
        "## 전수표",
        "",
        "| # | 스킬 | 영문 | 표의 사용 무기 | 앱의 무기 | 동작 | 속성 | 효과 |",
        "|---|---|---|---|---|---|---|---|",
    ]
    for r in rows:
        t = table[r["ko"]]
        eff = ", ".join(effects.get(r["ko"], [])) or "-"
        lines.append(
            f"| {r['no']} | {r['ko']} | {r['en']} | {r['weapon']} | {WEAPON_KO.get(t['weapon'], t['weapon'])} | "
            f"{labels.get(t['motion'], t['motion'])} | {ELEMENT_KO.get(t['element'], t['element'])} | {eff} |"
        )
    lines.append("")
    OUT.write_text("\n".join(lines), encoding="utf-8")
    print(f"{OUT.relative_to(ROOT)}: {len(rows)}행 · 동작 {len(by_motion)}종 · 무기 {len(by_weapon)}종")


if __name__ == "__main__":
    main()
