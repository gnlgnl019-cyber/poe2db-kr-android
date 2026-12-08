#!/usr/bin/env python3
"""선우휘님이 준 스킬 461종 표(사용 무기·사용 모션·효과)를 앱 표에 그대로 옮긴다.

입력은 `app/src/test/resources/skill-gems-461.tsv` (탭으로 나눈 7열):
  번호 · 스킬젬 이름(한글 (영문)) · 사용 무기 · 공격 유형 · 속성 · 스킬 사용 모션 · 효과

하는 일
  1. 461행을 읽어 사용 무기 → WeaponVisualType, 사용 모션 → SkillMotion 으로 옮긴다.
  2. `SkillProfiles.kt`의 GEMS 표(마커 사이)를 그 값으로 다시 쓴다. 형태·소환수는 기존 표에서
     이어받고, 모션이 형태를 바꾸는 경우(소환·명령·저주·징표·덫·토템·함성·깃발·오라)만 고친다.
  3. `SkillGemEffects.kt`(스킬별 효과 태그)를 효과 열의 문장에서 뽑아 다시 쓴다.
  4. 요약과 함께, 표와 앱이 어긋난 자리를 알려 준다.

    python3 scripts/apply_skill_tsv.py            # 표 갱신 + 요약
    python3 scripts/apply_skill_tsv.py --check    # 고치지 않고 어긋난 자리만
"""
from __future__ import annotations

import json
import re
import sys
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
TSV = ROOT / "app/src/test/resources/skill-gems-461.tsv"
PROFILES = ROOT / "app/src/main/java/com/sunuhwi/poe2dbkr/SkillProfiles.kt"
EFFECTS = ROOT / "app/src/main/java/com/sunuhwi/poe2dbkr/SkillGemEffects.kt"

BEGIN = "    // BEGIN GEMS — scripts/apply_skill_tsv.py 가 다시 쓴다"
END = "    // END GEMS"

# ---------------------------------------------------------------- 사용 무기

WEAPON = {
    "활": "BOW",
    "쇠뇌": "CROSSBOW",
    "창": "SPEAR",
    "육척봉": "QUARTERSTAFF",
    "철퇴(한손·양손)": "MACE",
    "양손 철퇴": "MACE",
    "한손 철퇴": "MACE",
    "단검": "DAGGER",
    "쌍단검 / 단검·패링 방패": "DAGGER",
    "검(한손·양손)": "SWORD",
    "양손 검": "SWORD",
    "양손 검 / 쌍검": "SWORD",
    "한손 도끼": "AXE",
    "방어도 있는 방패": "SHIELD",
    "방패": "SHIELD",
    "버클러": "SHIELD",
    "비무장": "NONE",
    "클로": "CLAW",
    "도리깨": "FLAIL",
    "마법봉": "WAND",
    # 부적 스킬은 모두 형태 변환(곰·늑대인간·와이번)이라 야수 몸으로 낸다 — 손에 무기를 들지 않는다.
    "부적": "NONE",
    "활 / 창": "BOW",
    "활 / 쇠뇌 / 창": "BOW",
    # 무기 무관 — 주문·소환은 지팡이를 든 마법사로, 버프·명령·덫·징표·함성·깃발은 맨손으로 그린다.
    "무기 무관(주문)": "STAFF",
    "무기 무관(소환)": "STAFF",
    "무기 무관(버프형)": "NONE",
    "무기 무관(명령)": "NONE",
    "무기 무관(덫)": "NONE",
    "무기 무관(징표)": "NONE",
    "무기 무관(함성)": "NONE",
    "무기 무관(깃발)": "NONE",
    "무기 무관(형태 변환)": "NONE",
    "무기 무관": "NONE",
    "모든 무도 무기": "NONE",
    "모든 무도 무기·비무장": "NONE",
    "무도 무기(부적 제외)": "NONE",
    "근접 무도 무기": "NONE",
    "근접 무도 무기·비무장": "NONE",
    "근접 무도 무기(부적 제외)": "NONE",
}

# 무기 열이 '모든/무기 무관'인데 동작이 무기를 확실히 쓰는 스킬
WEAPON_OVERRIDE = {
    "rain of blades": "SWORD",      # 칼날의 비 — 검을 비처럼 쏟는다
    "manifest weapon": "SWORD",     # 무기 현현 — 무기 복제품을 세운다
    "siege cascade": "CROSSBOW",
}

# 모션이 무기를 정하는 경우 (무기 열이 비었을 때만)
MOTION_WEAPON = {
    "SLAM": "MACE", "LEAP_SLAM": "MACE", "FISSURE": "MACE", "ARMOUR_BREAK": "MACE",
    "PERFECT_STRIKE": "MACE", "CLEAVE": "AXE", "STAB": "DAGGER", "FLICKER": "DAGGER",
    "SPEAR_THRUST": "SPEAR", "SPEAR_THROW": "SPEAR", "SHIELD_CHARGE": "SHIELD",
    "STAFF_SPIN": "QUARTERSTAFF", "FLAIL_SWING": "FLAIL", "MULTI_STRIKE": "SWORD",
    "SNIPE": "BOW", "DETONATING_ARROW": "BOW", "ARROW_RAIN": "BOW", "VOLLEY": "BOW",
    "ICE_SHOT": "BOW", "LIGHTNING_ARROW": "BOW", "TORNADO_SHOT": "BOW", "POISON_SHOT": "BOW",
    "CROSSBOW": "CROSSBOW", "CROSSBOW_SHOT": "CROSSBOW", "CROSSBOW_VOLLEY": "CROSSBOW",
    "GRENADE": "CROSSBOW", "OIL_GRENADE": "CROSSBOW",
}

# ---------------------------------------------------------------- 사용 모션

MOTION = {
    "버프": "SELF_BUFF",
    "오라": "AURA_PULSE",
    "소환": "SUMMON",
    "명령": "COMMAND",
    "연속 찌르기": "STAB",
    "살상 장법": "KILLING_PALM",
    "저주": "CURSE",
    "폭발": "ELEMENT_BURST",
    "도약 강타": "LEAP_SLAM",
    "폭발 유탄": "GRENADE",
    "쇠뇌 연사": "CROSSBOW_VOLLEY",
    "덫": "TRAP",
    "폭발 파동": "ELEMENT_NOVA",
    "지면 룬": "GROUND_RUNE",
    "지대 마법": "GROUND_ZONE",
    "창 던지기": "SPEAR_THROW",
    "주문 토템": "TOTEM",
    "방패 돌진": "SHIELD_CHARGE",
    "깃발": "BANNER",
    "바람 칼날": "WIND_BLADE",
    "낙뢰": "LIGHTNING_STRIKE",
    "내려찍기": "SLAM",
    "함성": "WAR_CRY",
    "화염구": "FIREBALL",
    "대지 균열": "FISSURE",
    "화살비": "ARROW_RAIN",
    "회오리바람": "CYCLONE",
    "얼음 폭발": "ICE_NOVA",
    "집중 광선": "CHANNEL_BEAM",
    "야수 강타": "BEAST_MAUL",
    "카오스 투사체": "CHAOS_BOLT",
    "맹독 사격": "POISON_SHOT",
    "징표": "MARK",
    "보주": "SPELL_ORB",
    "휩쓸기": "CLEAVE",
    "와이번 숨결": "WYVERN_BREATH",
    "서리 화살": "FROST_BOLT",
    "그림자 질주": "SHADOW_DASH",
    "창 찌르기": "SPEAR_THRUST",
    "육척봉 회전": "STAFF_SPIN",
    "영체 단검": "ETHEREAL_KNIVES",
    "얼음 화살": "ICE_SHOT",
    "번개 화살": "LIGHTNING_ARROW",
    "연발 사격": "BARRAGE",
    "연쇄 번개": "CHAIN_BOLT",
    "독구름": "POISON_CLOUD",
    "서리 폭탄": "FROST_BOMB",
    "돌개바람": "TWISTER",
    "연타": "PUNCH",
    "전염": "CHAOS_SPREAD",
    "물리 투사체": "PHYSICAL_BOLT",
    "사술 폭발": "HEX_BURST",
    "회오리 사격": "TORNADO_SHOT",
    "전기불꽃": "SPARK",
    "소용돌이 베기": "WHIRLING_SLASH",
    "기름 유탄": "OIL_GRENADE",
    "폭풍의 종": "TEMPEST_BELL",
    "선회 공격": "WHIRLING_ASSAULT",
    "점멸 타격": "FLICKER",
    "야수 포효": "BEAST_HOWL",
    "기름 포화": "OIL_BARRAGE",
    "도리깨 휘두르기": "FLAIL_SWING",
    "켈라리의 기만": "SPIRIT_GUST",
    "어둠": "DARKNESS",
    "칼날 소용돌이": "BLADE_VORTEX",
    "낙하 폭격": "SKY_BOMBARD",
}

# '기본 공격'·'지대 마법'은 스킬 설명에 맞는 전용 모션으로 나눈다.
SPECIAL_MOTION = {
    "snipe": "SNIPE",                       # 저격 — 집중해 시위를 당긴 한 발
    "detonating arrow": "DETONATING_ARROW", # 폭발 화살 — 꽂힌 뒤 터지는 화살
    "armour breaker": "ARMOUR_BREAK",       # 방어구 파괴자 — 밀어내며 방어구를 부순다
    "perfect strike": "PERFECT_STRIKE",     # 완벽한 타격 — 힘을 모아 내려치는 일격
    "armour piercing rounds": "CROSSBOW_SHOT",
    "high velocity rounds": "CROSSBOW_SHOT",
    "glacial bolt": "CROSSBOW_SHOT",
    "crossbow shot": "CROSSBOW_SHOT",
    "flame wall": "FLAME_WALL",
    "comet": "COMET",                       # 혜성 — 자기 이름의 동작을 그대로 쓴다
}

# 모션이 형태를 바꾸는 자리
FORM_BY_MOTION = {
    "SUMMON": "MINION",
    "COMMAND": "COMMAND",
    "CURSE": "CURSE",
    "MARK": "MARK",
    "TRAP": "TRAP",
    "TOTEM": "TOTEM",
    "WAR_CRY": "CRY",
    "BANNER": "BANNER",
    "AURA_PULSE": "AURA",
    "SELF_BUFF": "SELF_BUFF",
    "GROUND_RUNE": "GROUND_RUNE",
    "GROUND_ZONE": "GROUND_DOT",
    "FLAME_WALL": "GROUND_DOT",
    "SKY_BOMBARD": "SKY_STRIKE",
    "CHAOS_SPREAD": "CHAOS_SPREAD",
    "CHAOS_BOLT": "CHAOS_BOLT",
    "HEX_BURST": "HEX_BLAST",
    "SPIRIT_GUST": "SPIRIT_GUST",
    "DARKNESS": "DARKNESS",
    "POISON_CLOUD": "POISON_CLOUD",
    "SNIPE": "BOW",
    "DETONATING_ARROW": "BOW",
    "CROSSBOW_SHOT": "CROSSBOW",
    "ARMOUR_BREAK": "STRIKE",
    "PERFECT_STRIKE": "SLAM",
}

ELEMENT = {"물리": "PHYSICAL", "화염": "FIRE", "냉기": "COLD", "번개": "LIGHTNING", "카오스": "CHAOS"}

# ---------------------------------------------------------------- 효과 태그

# 효과 열의 문장에서 읽는 메커니즘. 전투 계산·연출이 실제로 쓰는 것만 담는다.
EFFECT_KEYS = [
    ("shock", ["감전"]),
    ("freeze", ["동결"]),
    ("ignite", ["점화"]),
    ("poison", ["중독"]),
    ("bleed", ["출혈"]),
    ("pin", ["고정"]),
    ("armourBreak", ["방어구"]),
    ("knockback", ["밀어내"]),
    ("stun", ["기절"]),
    ("slow", ["감속", "이동 속도"]),
    ("curse", ["저주"]),
    ("mark", ["징표"]),
    ("spread", ["퍼지", "전염"]),
    ("hexblast", ["사술 폭발", "기폭"]),
    ("remnant", ["잔류물", "주입"]),
    ("offering", ["공물"]),
    ("corpse", ["시신", "시체"]),
    ("cull", ["마무리 타격"]),
]


def read_tsv(path: Path) -> list[dict]:
    rows = []
    with path.open(encoding="utf-8") as f:
        header = f.readline()
        for line in f:
            parts = line.rstrip("\n").split("\t")
            if len(parts) < 7 or not parts[0].strip():
                continue
            m = re.search(r"\((.*)\)\s*$", parts[1])
            rows.append(
                {
                    "no": int(parts[0]),
                    "ko": parts[1][: m.start()].strip() if m else parts[1].strip(),
                    "en": m.group(1).strip() if m else "",
                    "weapon": parts[2].strip(),
                    "type": parts[3].strip(),
                    "element": parts[4].strip(),
                    "motion": parts[5].strip(),
                    "effect": parts[6].strip(),
                }
            )
    return rows


def parse_existing(src: str) -> dict[str, tuple[str, str]]:
    """기존 표에서 (형태, 소환수 키)를 이어받는다."""
    out = {}
    for m in re.finditer(
        r'SkillProfile\("([^"]*)",\s*"([^"]*)",\s*SkillElement\.(\w+),\s*SkillForm\.(\w+),'
        r'\s*WeaponVisualType\.(\w+),\s*(null|"[^"]*")',
        src,
    ):
        out[m.group(1)] = (m.group(4), m.group(6))
    return out


def motion_label(motion_text: str) -> str:
    return motion_text.split("—")[0].strip()


def pick_motion(row: dict) -> str:
    label = motion_label(row["motion"])
    en = row["en"].lower()
    if en in SPECIAL_MOTION:
        return SPECIAL_MOTION[en]
    if label in MOTION:
        return MOTION[label]
    if label == "기본 공격":
        return "DEFAULT"
    raise SystemExit(f"모션을 모르는 라벨: {row['ko']} / {label}")


def pick_weapon(row: dict, motion: str) -> str:
    en = row["en"].lower()
    # 형태 변환(곰·늑대인간·와이번)은 야수 몸으로 싸운다 — 손에 무기를 들지 않는다.
    if "형태 변환" in row["type"] or row["weapon"] == "부적":
        return "NONE"
    if en in WEAPON_OVERRIDE:
        return WEAPON_OVERRIDE[en]
    weapon = WEAPON.get(row["weapon"])
    if weapon is None:
        raise SystemExit(f"무기를 모르는 라벨: {row['ko']} / {row['weapon']}")
    # 맨손으로 쓰는 스킬(혼합물·장법)은 모션이 폭발·찌르기여도 무기를 들지 않는다.
    if row["weapon"] == "비무장":
        return "NONE"
    if weapon == "NONE" and motion in MOTION_WEAPON:
        # 무기 무관이라 적혀 있어도 동작이 무기를 쓰는 스킬(예: 칼날의 비)은 그 무기를 든다.
        return MOTION_WEAPON[motion]
    return weapon


def beast_of(row: dict) -> str:
    """형태 변환 스킬이면 어떤 야수 몸이 되는지."""
    kind = row["type"]
    if "형태 변환" not in kind:
        return "NONE"
    if "곰" in kind:
        return "BEAR"
    if "늑대인간" in kind:
        return "WEREWOLF"
    if "와이번" in kind:
        return "WYVERN"
    return "NONE"


def pick_form(old_form: str, motion: str) -> str:
    return FORM_BY_MOTION.get(motion, old_form)


def effect_spec(row: dict) -> dict[str, bool]:
    text = row["effect"]
    kind = row["type"]
    spec = {}
    for key, words in EFFECT_KEYS:
        spec[key] = any(word in text for word in words)
    text_l = text
    spec["armourBreak"] = (
        ("방어구" in text_l and "파괴" in text_l)
        or "방어도를 잃" in text_l
        or "방어도를 약화" in text_l
    )
    spec["curse"] = spec["curse"] or "저주" in kind or row["motion"].startswith("저주")
    spec["mark"] = spec["mark"] or "징표" in kind or row["motion"].startswith("징표")
    # '기절'은 피해를 주는 스킬의 부수 효과로 자주 나온다 — 그대로 둔다.
    spec["spread"] = spec["spread"] and row["en"].lower() in ("contagion",)
    spec["hexblast"] = row["en"].lower() == "hexblast"
    spec["offering"] = spec["offering"] or "공물" in row["type"]
    return spec


def kotlin_motion(motion: str) -> str:
    return f"SkillMotion.{motion}"


def generate(tsv: Path, write: bool) -> None:
    rows = read_tsv(tsv)
    src = PROFILES.read_text(encoding="utf-8")
    old = parse_existing(src)
    missing = [r["ko"] for r in rows if r["ko"] not in old]
    if missing:
        raise SystemExit(f"기존 표에 없는 스킬: {missing}")
    extra = [ko for ko in old if ko not in {r["ko"] for r in rows}]
    if extra:
        raise SystemExit(f"표에만 있는 스킬: {extra}")

    lines = []
    changed_weapon = []
    changed_motion = []
    default_skills = []
    for row in rows:
        old_form, old_minion = old[row["ko"]]
        motion = pick_motion(row)
        weapon = pick_weapon(row, motion)
        form = pick_form(old_form, motion)
        element = ELEMENT[row["element"]]
        minion = old_minion
        if form == "MINION" and minion == "null":
            minion = f'"{row["en"].lower()}"'
        if form != "MINION":
            minion = "null"
        beast = beast_of(row)
        beast_arg = "" if beast == "NONE" else f", BeastForm.{beast}"
        lines.append(
            f'    SkillProfile("{row["ko"]}", "{row["en"]}", SkillElement.{element}, '
            f"SkillForm.{form}, WeaponVisualType.{weapon}, {minion}, {kotlin_motion(motion)}{beast_arg}),"
        )
        if motion == "DEFAULT":
            default_skills.append(row["ko"])
        old_profile = re.search(
            rf'SkillProfile\("{re.escape(row["ko"])}", "[^"]*", SkillElement\.\w+, SkillForm\.\w+, '
            rf"WeaponVisualType\.(\w+)",
            src,
        )
        if old_profile and old_profile.group(1) != weapon:
            changed_weapon.append((row["ko"], old_profile.group(1), weapon))

    block = "\n".join([BEGIN] + lines + [END])
    if write:
        start = src.index("    // BEGIN GEMS") if "// BEGIN GEMS" in src else src.index(
            "    private val GEMS: List<SkillProfile> = listOf("
        )
        if "// BEGIN GEMS" in src:
            end = src.index(END) + len(END)
        else:
            end = src.index("    )\n\n    private val ENGLISH") + len("    )")
        src = src[:start] + block + src[end:]
        PROFILES.write_text(src, encoding="utf-8")

    # 효과 표
    eff_lines = []
    counts = Counter()
    for row in rows:
        spec = effect_spec(row)
        on = [k for k, v in spec.items() if v]
        if not on:
            continue
        for k in on:
            counts[k] += 1
        args = ", ".join(f"{k} = true" for k in on)
        eff_lines.append(f'        "{row["ko"]}" to SkillEffectSpec({args}),')
    if write:
        EFFECTS.write_text(
            """package com.sunuhwi.poe2dbkr

/**
 * 스킬 461종의 효과 태그 — `skill-gems-461.tsv`의 효과 열에서 뽑았다.
 *
 * `BattleSim`은 이 표를 보고 명중한 적에게 감전·동결·점화·중독·출혈·고정·방어구 파괴·밀어내기·
 * 감속을 실제로 걸고, 화면은 그 상태(가시에 고정된 몸, 갈라진 방어구, 독 안개, 피 자국)를 그린다.
 * 표에 없는 스킬은 이름 규칙([SkillElement])만 쓰고 아무 상태도 걸지 않는다.
 */
data class SkillEffectSpec(
    val shock: Boolean = false,
    val freeze: Boolean = false,
    val ignite: Boolean = false,
    val poison: Boolean = false,
    val bleed: Boolean = false,
    /** 땅·가시·사슬에 고정 — 움직이지 못한다 */
    val pin: Boolean = false,
    /** 방어구 파괴 — 받는 피해가 늘어난다 */
    val armourBreak: Boolean = false,
    val knockback: Boolean = false,
    val stun: Boolean = false,
    val slow: Boolean = false,
    val curse: Boolean = false,
    val mark: Boolean = false,
    /** 전염 — 죽으면 주변으로 지속 피해가 옮는다 */
    val spread: Boolean = false,
    /** 사술 폭발 — 걸린 저주를 기폭한다 */
    val hexblast: Boolean = false,
    /** 주입·잔류물을 남긴다 */
    val remnant: Boolean = false,
    val offering: Boolean = false,
    val corpse: Boolean = false,
    /** 마무리 타격 — 생명력이 낮은 적을 즉시 처치한다 */
    val cull: Boolean = false,
) {
    val ailmentCount: Int get() = listOf(shock, freeze, ignite, poison, bleed).count { it }
    val isEmpty: Boolean get() = this == EMPTY

    companion object {
        val EMPTY = SkillEffectSpec()
    }
}

object SkillGemEffects {

    private val RAW: List<Pair<String, SkillEffectSpec>> = listOf(
""" + "\n".join(eff_lines) + """
    )

    private val TABLE: Map<String, SkillEffectSpec> = buildMap {
        for ((name, spec) in RAW) put(SkillProfiles.normalize(name), spec)
    }

    /** 스킬 이름(한글·영문)으로 효과를 찾는다 */
    fun of(name: String): SkillEffectSpec {
        if (name.isBlank()) return SkillEffectSpec.EMPTY
        TABLE[SkillProfiles.normalize(name)]?.let { return it }
        SkillProfiles.tableLookup(name)?.let { profile ->
            TABLE[SkillProfiles.normalize(profile.ko)]?.let { return it }
        }
        return SkillEffectSpec.EMPTY
    }

    /** 표에 적어 둔 스킬 수 */
    val size: Int get() = RAW.size
}
""",
            encoding="utf-8",
        )

    print(f"스킬 {len(rows)}건 → 표 {len(lines)}줄")
    print("무기 교정", len(changed_weapon), "건")
    for ko, before, after in changed_weapon:
        print(f"  {ko}: {before} → {after}")
    print("기본 공격으로 남는 스킬", default_skills)
    print("모션 분포", Counter(pick_motion(r) for r in rows).most_common())
    print("무기 분포", Counter(pick_weapon(r, pick_motion(r)) for r in rows).most_common())
    print("효과 표", sum(1 for r in rows if effect_spec(r) and any(effect_spec(r).values())), "건")
    print("효과 태그 분포", counts.most_common())


if __name__ == "__main__":
    generate(TSV, write="--check" not in sys.argv)
