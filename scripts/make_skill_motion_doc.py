#!/usr/bin/env python3
"""분류표를 사람이 읽는 문서로 뽑는다.

`scripts/classify_skill_gems.py`가 만든 `.cache/motion/classified.tsv`를 읽어
`docs/skill-motions.md`에 스킬 젬 461개의 속성·형태·모션·무기·소환수 표를 적는다.
"""
from collections import Counter, defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / ".cache/motion/classified.tsv"
OUT = ROOT / "docs/skill-motions.md"

# SkillForms.motionOf 와 같은 규칙
MOTION = {
    "STRIKE": "기본 공격", "MULTI_STRIKE": "연속 찌르기", "STAB": "연속 찌르기", "CLEAVE": "휩쓸기",
    "SLAM": "내려찍기", "LEAP_SLAM": "도약 강타", "FISSURE": "대지 균열", "WHIRL": "회오리바람",
    "WHIRLING_ASSAULT": "선회 공격", "WHIRL_SLASH": "소용돌이 베기", "TWISTER": "돌개바람",
    "BELL": "폭풍의 종", "SHIELD": "방패 돌진", "SHIELD_THROW": "창 던지기",
    "SPEAR_THRUST": "창 찌르기", "SPEAR_THROW": "창 던지기", "STAFF_SPIN": "육척봉 회전",
    "FLAIL": "도리깨 휘두르기", "UNARMED": "연타", "DASH_STRIKE": "살상 장법", "FLICKER": "점멸 타격",
    "DASH": "그림자 질주", "WIND": "바람 칼날", "KNIVES": "영체 단검", "BLADE_VORTEX": "칼날 소용돌이",
    "BOW": "기본 공격", "VOLLEY": "연발 사격", "ARROW_RAIN": "화살비", "LIGHTNING_ARROW": "번개 화살",
    "ICE_SHOT": "얼음 화살", "TORNADO_SHOT": "회오리 사격", "CROSSBOW": "기본 공격",
    "CROSSBOW_VOLLEY": "쇠뇌 연사", "GRENADE": "폭발 유탄", "OIL_GRENADE": "기름 유탄",
    "PROJECTILE": "주문 투사체", "CHAOS_BOLT": "카오스 투사체", "CHAOS_SPREAD": "전염",
    "CHAIN": "연쇄 번개", "SPELL_ORB": "보주", "ELEMENT_NOVA": "폭발 파동", "ELEMENT_BURST": "폭발",
    "SKY_STRIKE": "혜성", "LIGHTNING_STRIKE": "낙뢰", "BEAM": "집중 광선", "GROUND_DOT": "화염 벽",
    "GROUND_RUNE": "부적", "POISON_CLOUD": "독구름", "POISON_SHOT": "맹독 사격",
    "MINION": "소환", "COMMAND": "명령", "CURSE": "저주", "MARK": "징표", "HEX_BLAST": "사술 폭발",
    "TRAP": "덫", "TOTEM": "주문 토템", "CRY": "함성", "BANNER": "깃발", "AURA": "오라",
    "SELF_BUFF": "버프", "BEAR": "야수 강타", "WOLF": "휩쓸기", "WYVERN": "와이번 숨결",
    "BEAST_HOWL": "야수 포효", "OIL": "기름 포화", "SPARK": "전기불꽃", "FROST_BOMB": "서리 폭탄",
    "DARKNESS": "어둠", "SPIRIT_GUST": "켈라리의 기만",
}


def main():
    rows = [l.split("\t") for l in SRC.read_text().split("\n") if l.strip()]
    by_element = Counter(r[3] for r in rows)
    by_form = Counter(r[4] for r in rows)
    by_motion = Counter(MOTION.get(r[4], r[4]) for r in rows)
    lines = [
        "# 스킬 젬 인게임 모션 전수표",
        "",
        "카탈로그의 액티브 스킬 젬 461개를 poe2db 태그와 설명으로 하나씩 분류한 결과다.",
        "속성(물리·화염·냉기·번개·카오스)과 동작 형태를 따로 정하고, 그 둘로 모션·무기·소환수 행동을 고른다.",
        "",
        "`scripts/classify_skill_gems.py`가 표를 만들고 `SkillProfiles.kt`가 앱에서 같은 표를 쓴다.",
        "`SkillProfileAuditTest`가 461건 전수를 다시 검증한다 (표에 없는 스킬 0건, 근거 없이 번개가 되는 스킬 0건).",
        "",
        "## 속성 분포",
        "",
        "| 속성 | 스킬 수 |",
        "|---|---|",
    ]
    for el, n in by_element.most_common():
        lines.append(f"| {el} | {n} |")
    lines += ["", "## 모션 분포", "", "| 모션 | 스킬 수 |", "|---|---|"]
    for m, n in by_motion.most_common():
        lines.append(f"| {m} | {n} |")
    lines += ["", f"모션 {len(by_motion)}종 · 동작 형태 {len(by_form)}종.", ""]

    grouped = defaultdict(list)
    for r in rows:
        grouped[r[3]].append(r)
    for el in ["물리", "화염", "냉기", "번개", "카오스"]:
        if not grouped[el]:
            continue
        lines += [f"## {el} ({len(grouped[el])})", "", "| 스킬 | 영문 | 태그 | 형태 | 모션 | 무기 | 소환수 |", "|---|---|---|---|---|---|---|"]
        for ko, en, tags, e, form, weapon, minion in sorted(grouped[el], key=lambda x: (x[4], x[1])):
            lines.append(
                f"| {ko} | {en} | {tags.replace(',', ' ')} | {form} | {MOTION.get(form, form)} | "
                f"{weapon} | {minion if minion != '-' else ''} |"
            )
        lines.append("")
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text("\n".join(lines))
    print(f"{OUT} · 스킬 {len(rows)}건 · 모션 {len(by_motion)}종")


if __name__ == "__main__":
    main()
