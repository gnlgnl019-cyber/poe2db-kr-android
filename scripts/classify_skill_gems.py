#!/usr/bin/env python3
"""카탈로그의 액티브 스킬 젬을 인게임 모션/이펙트/무기로 분류한다.

`app/src/main/assets/poe2db_kr.json`의 스킬 젬(461개)마다 태그와 설명을 읽어
- 피해 속성(물리/화염/냉기/번개/카오스)
- 동작 형태(근접 타격·강타·화살·쇠뇌·유탄·투사체·폭발·저주·징표·소환·오라…)
- 손에 드는 무기
- 소환수라면 어떤 소환수인지
를 정하고, 결과를 TSV와 Kotlin 표로 뽑는다.

분류는 규칙(태그 + 설명 문장 + 이름)으로 하고, 규칙이 놓치는 스킬만 OVERRIDE에 적는다.

2026-12-08부터는 선우휘님이 준 461행 표(`app/src/test/resources/skill-gems-461.tsv`)가 기준이다.
앱 표(`SkillProfiles.kt`의 GEMS)와 효과 표는 `scripts/apply_skill_tsv.py`가 그 표에서 옮기고,
이 스크립트는 규칙 분류가 표와 얼마나 다른지 견줘 보는 용도로 남겨 둔다.

    python3 scripts/classify_skill_gems.py            # 요약과 TSV
    python3 scripts/classify_skill_gems.py kotlin     # SkillProfiles.kt 표 출력
    python3 scripts/classify_skill_gems.py dump       # 전수 목록
"""
import json
import sys
from collections import Counter, defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CATALOG = ROOT / "app/src/main/assets/poe2db_kr.json"

ELEMENTS = ["물리", "화염", "냉기", "번개", "카오스"]

# 태그·설명으로는 갈리지 않는 스킬의 속성.
ELEMENT_OVERRIDE = {
    "skeletal sniper": "카오스",      # 가스 화살·중독
    "poison trap": "카오스",
    "gas arrow": "카오스",
    "decompose": "카오스",
    "flame breath": "화염",           # 와이번 화염 숨결
    "concussive trap": "물리",        # 충격파
    "mortar cannon": "화염",          # 박격포 유탄
    "gas grenade": "화염",
    "toxic domain": "카오스",
    "plague bearer": "카오스",
    "seismic cry": "물리",
    "elemental weakness": "카오스",   # 원소 저주 — 사술 문양
    "enfeeble": "카오스",
    "temporal chains": "카오스",
    "vulnerability": "물리",
    "repulsion": "물리",
    "shattering spite": "물리",
    "bloodhound's mark": "물리",
    "sniper's mark": "물리",
    "time freeze": "냉기",
    "elemental expression": "화염",
    "elemental storm": "번개",
    "galvanic field": "번개",
}

# 이름(영문 소문자) → (형태, 소환수 키). 규칙이 틀리는 스킬만 여기에 적는다.
OVERRIDE = {
    # --- 저주·징표·사술 ---------------------------------------------------
    "hexblast": ("HEX_BLAST", None),
    "blasphemy": ("AURA", None),
    "contagion": ("CHAOS_SPREAD", None),
    "essence drain": ("CHAOS_BOLT", None),
    "soulrend": ("CHAOS_BOLT", None),
    "chaos bolt": ("CHAOS_BOLT", None),
    "coiling bolts": ("CHAOS_BOLT", None),
    "wither": ("BEAM", None),
    "profane ritual": ("GROUND_RUNE", None),
    "despair": ("CURSE", None),
    "enfeeble": ("CURSE", None),
    "vulnerability": ("CURSE", None),
    "temporal chains": ("CURSE", None),
    "elemental weakness": ("CURSE", None),
    "inevitable agony": ("CURSE", None),
    "untether": ("CURSE", None),
    "engulf in darkness": ("CURSE", None),
    "whispers of the damned": ("CURSE", None),
    "sniper's mark": ("MARK", None),
    "voltaic mark": ("MARK", None),
    "freezing mark": ("MARK", None),
    "bloodhound's mark": ("MARK", None),
    # --- 뼈·시체 계열 -----------------------------------------------------
    "bone cage": ("ELEMENT_NOVA", None),
    "bone blast": ("GROUND_RUNE", None),
    "detonate dead": ("ELEMENT_BURST", None),
    "detonate living": ("ELEMENT_BURST", None),
    "volatile dead": ("ELEMENT_BURST", None),
    "feast of flesh": ("ELEMENT_BURST", None),
    "grim pillars": ("SKY_STRIKE", None),
    "unearth": ("MINION", "bone construct"),
    "dark pact": ("ELEMENT_BURST", None),
    "abyssal pact": ("ELEMENT_BURST", None),
    "decompose": ("POISON_CLOUD", None),
    "briarpatch": ("AURA", None),
    "entangle": ("GROUND_DOT", None),
    "thrashing vines": ("GROUND_DOT", None),
    "exsanguinate": ("ELEMENT_BURST", None),
    "mana drain": ("BEAM", None),
    "power siphon": ("BEAM", None),
    "bursting fen toad": ("MINION", "witchtoad"),
    "reap": ("WIND", None),
    # --- 소환 --------------------------------------------------------------
    "skeletal sniper": ("MINION", "skeletal sniper"),
    "skeletal arsonist": ("MINION", "skeletal arsonist"),
    "skeletal frost mage": ("MINION", "skeletal frost mage"),
    "skeletal storm mage": ("MINION", "skeletal storm mage"),
    "skeletal warrior": ("MINION", "skeletal warrior"),
    "skeletal brute": ("MINION", "skeletal brute"),
    "skeletal reaver": ("MINION", "skeletal reaver"),
    "skeletal cleric": ("MINION", "skeletal cleric"),
    "raise zombie": ("MINION", "raise zombie"),
    "bind spectre": ("MINION", "bind spectre"),
    "raging spirits": ("MINION", "raging spirits"),
    "ravenous swarm": ("MINION", "ravenous swarm"),
    "azmerian swarms": ("MINION", "azmerian swarms"),
    "verisium manifestations": ("MINION", "verisium manifestation"),
    "covenant of ghorr": ("MINION", "carrion flies"),
    "supporting fire": ("MINION", "artillery skeleton"),
    "summon squire": ("MINION", "squire"),
    "demon magus": ("MINION", "demon magus"),
    "spirit vessel": ("MINION", "spirit vessel"),
    "kelari's malediction": ("MINION", "carrion beetle"),
    "spiraling conspiracy": ("MINION", "mist raven swarm"),
    "wardbound minions": ("MINION", "wardbound caster"),
    "ancestral spirits": ("MINION", "ancestral spirit"),
    "eternal march": ("MINION", "eternal march"),
    "skyfall": ("SKY_STRIKE", None),
    "tame beast": ("MINION", "tame beast"),
    "wolf pack": ("MINION", "wolf pack"),
    "cackling companions": ("MINION", "cackling companions"),
    "mist raven": ("MINION", "mist raven"),
    "summon infernal hound": ("MINION", "infernal hound"),
    "wild protector": ("MINION", "wild protector"),
    "azmerian wolf": ("MINION", "azmerian wolf"),
    "rhoa mount": ("MINION", "rhoa mount"),
    "manifest weapon": ("MINION", "manifest weapon"),
    "virtuous barrier": ("SELF_BUFF", None),
    # --- 명령(진 소환수) ---------------------------------------------------
    "ruzhan's trap": ("COMMAND", None),
    "ruzhan's fury": ("COMMAND", None),
    "ruzhan's reckoning": ("COMMAND", None),
    "kelari's deception": ("COMMAND", None),
    "kelari's judgment": ("COMMAND", None),
    "navira's well": ("COMMAND", None),
    "navira's fracturing": ("COMMAND", None),
    "navira's oasis": ("COMMAND", None),
    "ruzhan, the blazing sword": ("MINION", "ruzhan"),
    "kelari, the tainted sands": ("MINION", "kelari"),
    "navira, the last mirage": ("MINION", "navira"),
    # --- 하늘에서 떨어지는 것 ---------------------------------------------
    "comet": ("SKY_STRIKE", None),
    "firestorm": ("SKY_STRIKE", None),
    "icestorm": ("SKY_STRIKE", None),
    "thunderstorm": ("SKY_STRIKE", None),
    "lightning bolt": ("LIGHTNING_STRIKE", None),
    "stormcaller arrow": ("LIGHTNING_STRIKE", None),
    "conductive runes": ("LIGHTNING_STRIKE", None),
    "falling thunder": ("LEAP_SLAM", None),
    "lightning rod": ("GROUND_RUNE", None),
    "molten forge": ("SKY_STRIKE", None),
    "rain of steel": ("ARROW_RAIN", None),
    "rain of blades": ("ARROW_RAIN", None),
    "the stars answer": ("ELEMENT_BURST", None),
    "apocalypse": ("SKY_STRIKE", None),
    "fragments of the past": ("SKY_STRIKE", None),
    "elemental storm": ("SKY_STRIKE", None),
    "plasma blast": ("LIGHTNING_STRIKE", None),
    # --- 광선·집중 유지 ---------------------------------------------------
    "incinerate": ("BEAM", None),
    "flameblast": ("ELEMENT_NOVA", None),
    "bonestorm": ("PROJECTILE", None),
    "snipe": ("BOW", None),
    "runic reprieve": ("SELF_BUFF", None),
    "meditate": ("SELF_BUFF", None),
    "runic tempering": ("SELF_BUFF", None),
    "duplicity": ("SELF_BUFF", None),
    "soul extraction": ("BEAM", None),
    "blade vortex": ("BLADE_VORTEX", None),
    # --- 지대·부적 ---------------------------------------------------------
    "sigil of power": ("GROUND_RUNE", None),
    "rite of restoration": ("GROUND_RUNE", None),
    "consecrate": ("GROUND_RUNE", None),
    "flame wall": ("GROUND_DOT", None),
    "solar orb": ("SPELL_ORB", None),
    "orb of storms": ("SPELL_ORB", None),
    "ball lightning": ("SPELL_ORB", None),
    "eye of winter": ("SPELL_ORB", None),
    "frost bomb": ("SPELL_ORB", None),
    "frost wall": ("GROUND_RUNE", None),
    "galvanic field": ("AURA", None),
    "mana tempest": ("GROUND_DOT", None),
    "volcano": ("GROUND_DOT", None),
    "blade plunge": ("GROUND_DOT", None),
    "glacial cascade": ("GROUND_DOT", None),
    "tornado": ("TWISTER", None),
    "living bomb": ("GROUND_DOT", None),
    "snap": ("ELEMENT_BURST", None),
    "frostflame nova": ("ELEMENT_NOVA", None),
    "enervating nova": ("ELEMENT_NOVA", None),
    "moment of vulnerability": ("ELEMENT_NOVA", None),
    "time freeze": ("ELEMENT_NOVA", None),
    "voltaic barrier": ("GROUND_RUNE", None),
    "encase in jade": ("SELF_BUFF", None),
    "shattering spite": ("ELEMENT_NOVA", None),
    "righteous descent": ("LEAP_SLAM", None),
    "elemental surge": ("SELF_BUFF", None),
    "vivid stampede": ("LEAP_SLAM", None),
    "pyromantic pact": ("SELF_BUFF", None),
    "hollow focus": ("SELF_BUFF", None),
    "hollow resonance": ("SELF_BUFF", None),
    "hollow form": ("WHIRL", None),
    "unbound avatar": ("SELF_BUFF", None),
    "demon form": ("SELF_BUFF", None),
    "queen's procession": ("DASH", None),
    "into the breach": ("SELF_BUFF", None),
    "frozen locus": ("LEAP_SLAM", None),
    "lightning warp": ("LIGHTNING_STRIKE", None),
    "cold snap": ("ELEMENT_BURST", None),
    # --- 근접 무기별 -------------------------------------------------------
    "axe slash": ("STRIKE", None),
    "sword slash": ("STRIKE", None),
    "mace strike": ("STRIKE", None),
    "claw stab": ("STAB", None),
    "dagger stab": ("STAB", None),
    "flail strike": ("FLAIL", None),
    "quarterstaff strike": ("STAFF_SPIN", None),
    "spear stab": ("SPEAR_THRUST", None),
    "punch": ("UNARMED", None),
    "bow shot": ("BOW", None),
    "crossbow shot": ("CROSSBOW", None),
    "spear throw": ("SPEAR_THROW", None),
    "shield charge": ("SHIELD", None),
    "raise shield": ("SHIELD", None),
    "parry": ("SHIELD", None),
    "shield wall": ("SHIELD", None),
    "resonating shield": ("SHIELD", None),
    "fortifying cry": ("SHIELD", None),
    "soaring midnight": ("SHIELD_THROW", None),
    "magma barrier": ("SELF_BUFF", None),
    "whirling assault": ("WHIRLING_ASSAULT", None),
    "spark": ("SPARK", None),
    "oil grenade": ("OIL_GRENADE", None),
    "oil barrage": ("OIL", None),
    "frost bomb": ("FROST_BOMB", None),
    "ferocious roar": ("BEAST_HOWL", None),
    "ice nova": ("ELEMENT_NOVA", None),
    "whirling slash": ("WHIRL_SLASH", None),
    "tempest bell": ("BELL", None),
    "tempest flurry": ("MULTI_STRIKE", None),
    "charged staff": ("STAFF_SPIN", None),
    "gathering storm": ("STAFF_SPIN", None),
    "storm wave": ("WIND", None),
    "wave of frost": ("WIND", None),
    "killing palm": ("DASH_STRIKE", None),
    "staggering palm": ("DASH_STRIKE", None),
    "shattering palm": ("DASH_STRIKE", None),
    "hand of chayula": ("DASH_STRIKE", None),
    "crushing fear": ("DASH_STRIKE", None),
    "flicker strike": ("FLICKER", None),
    "shadow assault": ("MULTI_STRIKE", None),
    "shadow extraction": ("MULTI_STRIKE", None),
    "bloodied blade": ("MULTI_STRIKE", None),
    "haemorrhage": ("MULTI_STRIKE", None),
    "perforate": ("MULTI_STRIKE", None),
    "rapid assault": ("MULTI_STRIKE", None),
    "disengage": ("DASH", None),
    "pounce": ("LEAP_SLAM", None),
    "siphoning strike": ("DASH_STRIKE", None),
    "ice strike": ("MULTI_STRIKE", None),
    "crackling palm": ("UNARMED", None),
    "cyclone": ("WHIRL", None),
    "whirling blades": ("KNIVES", None),
    "slicing winds": ("WIND", None),
    "wind blast": ("WIND", None),
    "sand scour": ("WIND", None),
    "worldcutter": ("MULTI_STRIKE", None),
    "rending dash": ("DASH_STRIKE", None),
    "earthrend": ("FISSURE", None),
    "charged slash": ("WIND", None),
    "engage": ("SHIELD", None),
    "honourbound blade": ("SELF_BUFF", None),
    "liberator's chariot": ("WHIRL", None),
    "blade of night": ("DASH_STRIKE", None),
    "viper strike": ("STAB", None),
    "rake": ("DASH_STRIKE", None),
    "blood hunt": ("DASH_STRIKE", None),
    "cull the weak": ("DASH_STRIKE", None),
    "fangs of frost": ("STAB", None),
    "primal strikes": ("STAB", None),
    "shred": ("MULTI_STRIKE", None),
    "rend": ("CLEAVE", None),
    "temper weapon": ("SELF_BUFF", None),
    "shroud": ("DASH", None),
    "arcane parry": ("SELF_BUFF", None),
    "nightmare": ("SELF_BUFF", None),
    "spearfield": ("FISSURE", None),
    "elemental sundering": ("ELEMENT_NOVA", None),
    "wind serpent's fury": ("WHIRL", None),
    "boneshatter": ("SLAM", None),
    "armour breaker": ("STRIKE", None),
    "perfect strike": ("STRIKE", None),
    # 형태 변환
    "furious slam": ("BEAR", None),
    "fury of the mountain": ("BEAR", None),
    "rampage": ("BEAR", None),
    "molten crash": ("BEAR", None),
    "maul": ("BEAR", None),
    "walking calamity": ("SELF_BUFF", None),
    "rolling magma": ("WYVERN", None),
    "wing blast": ("WYVERN", None),
    "devour": ("WYVERN", None),
    "flame breath": ("WYVERN", None),
    "oil barrage": ("OIL", None),
    "lunar assault": ("WOLF", None),
    "cross slash": ("WOLF", None),

    "wind dancer": ("SELF_BUFF", None),
    "iron ward": ("SELF_BUFF", None),
    "hollow shell": ("SELF_BUFF", None),
    "spiral volley": ("VOLLEY", None),
    "bleeding concoction": ("GRENADE", None),
    "explosive concoction": ("GRENADE", None),
    "fulminating concoction": ("GRENADE", None),
    "acidic concoction": ("GRENADE", None),
    "shattering concoction": ("GRENADE", None),
    # --- 함성·깃발 ---------------------------------------------------------
    "intimidate": ("CRY", None),
    "infernal cry": ("CRY", None),
    "seismic cry": ("CRY", None),
    "ancestral cry": ("CRY", None),
    "lunar blessing": ("CRY", None),
    "arctic howl": ("CRY", None),
    "ferocious roar": ("CRY", None),
    "karui standard": ("BANNER", None),
    "vaal standard": ("BANNER", None),
    "maraketh standard": ("BANNER", None),
    "ezomyte standard": ("BANNER", None),
    # --- 덫 ---------------------------------------------------------------
    "detonate": ("TRAP", None),
    "dart traps": ("TRAP", None),
    "cluster trap": ("TRAP", None),
    "shrapnel trap": ("TRAP", None),
    "fire trap": ("TRAP", None),
    "poison trap": ("TRAP", None),
    "freezing trap": ("TRAP", None),
    "electrocution trap": ("TRAP", None),
    "concussive trap": ("TRAP", None),
    "null trap": ("TRAP", None),
    "trail of caltrops": ("AURA", None),
    "contingency plan": ("SELF_BUFF", None),
    # --- 탄약·쇠뇌 ---------------------------------------------------------
    "fragmentation rounds": ("CROSSBOW_VOLLEY", None),
    "permafrost bolts": ("CROSSBOW_VOLLEY", None),
    "ice shards": ("CROSSBOW_VOLLEY", None),
    "rapid shot": ("CROSSBOW_VOLLEY", None),
    "galvanic shards": ("CROSSBOW_VOLLEY", None),
    "shockburst rounds": ("CROSSBOW_VOLLEY", None),
    "stormblast bolts": ("CROSSBOW_VOLLEY", None),
    "hailstorm rounds": ("CROSSBOW_VOLLEY", None),
    "siege cascade": ("ARROW_RAIN", None),
    "explosive shot": ("GRENADE", None),
    "incendiary shot": ("CROSSBOW_VOLLEY", None),
    "armour piercing rounds": ("CROSSBOW", None),
    "high velocity rounds": ("CROSSBOW", None),
    "glacial bolt": ("CROSSBOW", None),
    "requiem": ("CROSSBOW_VOLLEY", None),
    "emergency reload": ("SELF_BUFF", None),
    "artillery ballista": ("TOTEM", None),
    "siege ballista": ("TOTEM", None),
    "mortar cannon": ("TOTEM", None),
    "black powder blitz": ("AURA", None),
    # --- 유탄 -------------------------------------------------------------
    "oil grenade": ("GRENADE", None),
    "gas grenade": ("GRENADE", None),
    "flash grenade": ("GRENADE", None),
    "cluster grenade": ("GRENADE", None),
    "voltaic grenade": ("GRENADE", None),
    "explosive grenade": ("GRENADE", None),
    # --- 활 ---------------------------------------------------------------
    "lightning arrow": ("LIGHTNING_ARROW", None),
    "ice shot": ("ICE_SHOT", None),
    "tornado shot": ("TORNADO_SHOT", None),
    "barrage": ("VOLLEY", None),
    "rain of arrows": ("ARROW_RAIN", None),
    "poisonburst arrow": ("POISON_CLOUD", None),
    "gas arrow": ("POISON_CLOUD", None),
    "vine arrow": ("POISON_CLOUD", None),
    "toxic growth": ("POISON_CLOUD", None),
    "toxic domain": ("POISON_CLOUD", None),
    "pestilent volley": ("KNIVES", None),
    "detonating arrow": ("BOW", None),
    "freezing salvo": ("VOLLEY", None),
    "shockchain arrow": ("CHAIN", None),
    "magnetic salvo": ("LIGHTNING_STRIKE", None),
    "spiral volley": ("WHIRL", None),
    "phantasmal arrow": ("ARROW_RAIN", None),
    "escape shot": ("ICE_SHOT", None),
    "electrocuting arrow": ("LIGHTNING_ARROW", None),
    "ice-tipped arrows": ("SELF_BUFF", None),
    # --- 지속 피해·저주 오라 ----------------------------------------------
    "plague bearer": ("AURA", None),
    "withering presence": ("AURA", None),
    "impurity": ("AURA", None),
    "malice": ("AURA", None),
    "heart of ice": ("AURA", None),
    "fulmination": ("AURA", None),
}

# 뒤에 적힌 규칙이 앞을 덮어쓰는 경우를 바로잡는 최종값.
OVERRIDE.update({
    "twister": ("TWISTER", None),
    "axe slash": ("CLEAVE", None),
    "explosive spear": ("SPEAR_THROW", None),
    "lightning spear": ("SPEAR_THROW", None),
    "storm lance": ("SPEAR_THROW", None),
    "glacial lance": ("SPEAR_THROW", None),
    "whirlwind lance": ("SPEAR_THROW", None),
    "spear of solaris": ("SPEAR_THROW", None),
    "ethereal knives": ("KNIVES", None),
    "kelari's deception": ("SPIRIT_GUST", None),
    "cloak of darkness": ("DARKNESS", None),
    "poisonburst arrow": ("POISON_SHOT", None),
    "gas arrow": ("POISON_SHOT", None),
    "vine arrow": ("POISON_SHOT", None),
    "toxic growth": ("POISON_SHOT", None),
    "oil grenade": ("OIL_GRENADE", None),
    "oil barrage": ("OIL", None),
    "ferocious roar": ("BEAST_HOWL", None),
    "spark": ("SPARK", None),
    "frost bomb": ("FROST_BOMB", None),
    "ice nova": ("ELEMENT_NOVA", None),
})

# 형태만으로는 무기가 갈리지 않는 스킬.
WEAPON_OVERRIDE = {
    "spearfield": "SPEAR",
    "elemental sundering": "SPEAR",
    "wind serpent's fury": "SPEAR",
    "thunderous leap": "SPEAR",
    "explosive spear": "SPEAR",
    "lightning spear": "SPEAR",
    "storm lance": "SPEAR",
    "glacial lance": "SPEAR",
    "whirlwind lance": "SPEAR",
    "spear of solaris": "SPEAR",
    "thrust": "SPEAR",
    "fangs of frost": "DAGGER",
    "primal strikes": "SPEAR",
    "viper strike": "DAGGER",
    "shred": "CLAW",
    "rake": "CLAW",
    "rend": "CLAW",
    "maul": "CLAW",
    "lunar assault": "CLAW",
    "cross slash": "CLAW",
    "pounce": "CLAW",
    "wave of frost": "QUARTERSTAFF",
    "storm wave": "QUARTERSTAFF",
    "glacial cascade": "QUARTERSTAFF",
    "frozen locus": "QUARTERSTAFF",
    "tempest flurry": "QUARTERSTAFF",
    "ice strike": "QUARTERSTAFF",
    "killing palm": "NONE",
    "staggering palm": "NONE",
    "shattering palm": "NONE",
    "crackling palm": "NONE",
    "hand of chayula": "NONE",
    "flicker strike": "DAGGER",
    "shadow assault": "DAGGER",
    "shadow extraction": "DAGGER",
    "bloodied blade": "SWORD",
    "haemorrhage": "SWORD",
    "worldcutter": "SWORD",
    "earthrend": "SWORD",
    "charged slash": "SWORD",
    "blade of night": "DAGGER",
    "blade plunge": "SWORD",
    "rending dash": "SWORD",
    "slicing winds": "SWORD",
    "whirling blades": "DAGGER",
    "pestilent volley": "DAGGER",
    "perforate": "SPEAR",
    "rapid assault": "SPEAR",
    "engage": "SHIELD",
    "soaring midnight": "SHIELD",
    "shield charge": "SHIELD",
    "raise shield": "SHIELD",
    "shield wall": "SHIELD",
    "resonating shield": "SHIELD",
    "parry": "SHIELD",
    "fortifying cry": "SHIELD",
    "molten blast": "MACE",
    "forge hammer": "MACE",
    "hammer of the gods": "MACE",
    "supercharged slam": "MACE",
    "rolling slam": "MACE",
    "leap slam": "MACE",
    "vaulting impact": "MACE",
    "rolling magma": "NONE",
    "wing blast": "NONE",
    "devour": "NONE",
    "flame breath": "NONE",
    "furious slam": "NONE",
    "fury of the mountain": "NONE",
    "rampage": "NONE",
    "molten crash": "NONE",
    "oil barrage": "NONE",
    "shred ": "CLAW",
    "boneshatter": "MACE",
    "earthquake": "MACE",
    "sunder": "MACE",
    "earthshatter": "MACE",
    "volcanic fissure": "MACE",
    "stampede": "MACE",
    "guillotine": "AXE",
    "shockchain arrow": "BOW",
    "stormcaller arrow": "BOW",
    "magnetic salvo": "BOW",
    "conductive runes": "SWORD",
    "rain of blades": "SWORD",
    "rain of steel": "SWORD",
    "spiral volley": "BOW",
    "cyclone": "QUARTERSTAFF",
    "whirling assault": "QUARTERSTAFF",
    "wind serpent's fury": "SPEAR",
    "reap": "STAFF",
    "grim pillars": "STAFF",
    "bone cage": "STAFF",
    "punch": "NONE",
    "ruzhan's fury": "SWORD",
    "summon squire": "STAFF",
    "emergency reload": "CROSSBOW",
    "ic e": "NONE",
}


def element_of(g):
    en = g["nameEn"].lower().strip()
    if en in ELEMENT_OVERRIDE:
        return ELEMENT_OVERRIDE[en]
    tags = g.get("tags") or []
    summary = g.get("summary") or ""
    present = [e for e in ELEMENTS if e in tags]
    non_phys = [e for e in present if e != "물리"]
    if non_phys:
        if len(non_phys) > 1:
            s = summary + " " + en
            for e, keys in (
                ("화염", ["화염", "불", "Fire"]),
                ("냉기", ["냉기", "얼음", "Cold", "Frost", "Ice"]),
                ("번개", ["번개", "전기", "Lightning", "Volt"]),
            ):
                if e in non_phys and any(k in s for k in keys):
                    return e
        return non_phys[0]
    if present:
        return "물리"
    s = summary
    for e, keys in (
        ("카오스", ["카오스", "중독", "독성", "부패"]),
        ("화염", ["화염", "점화", "불타", "용암", "마그마"]),
        ("냉기", ["냉기", "동결", "얼음", "서리"]),
        ("번개", ["번개", "감전", "전기", "벼락"]),
    ):
        if any(k in s for k in keys):
            return e
    return "물리"


def weapon_of(g, form):
    en = g["nameEn"].lower().strip()
    if en in WEAPON_OVERRIDE:
        return WEAPON_OVERRIDE[en]
    tags = g.get("tags") or []
    s = g.get("summary") or ""
    name = g["name"]
    if "탄약" in tags:
        return "CROSSBOW"
    if form == "BOW" or form in ("VOLLEY", "ARROW_RAIN", "LIGHTNING_ARROW", "ICE_SHOT", "TORNADO_SHOT", "POISON_CLOUD", "POISON_SHOT"):
        return "BOW"
    if form in ("GRENADE", "OIL_GRENADE"):
        return "CROSSBOW"
    if "방패" in s:
        return "SHIELD"
    if "육척봉" in s or "육척봉" in name:
        return "QUARTERSTAFF"
    if "창" in s or "창" in name:
        return "SPEAR"
    if "도리깨" in s:
        return "FLAIL"
    if "도끼" in s:
        return "AXE"
    if "철퇴" in s or "망치" in s:
        return "MACE"
    if "단검" in s:
        return "DAGGER"
    if "클로" in s or "발톱" in s:
        return "CLAW"
    if "검" in s:
        return "SWORD"
    if "화살" in s and "공격" in tags:
        return "BOW"
    if form in ("TRAP", "TOTEM", "BANNER", "CRY", "AURA", "SELF_BUFF", "CURSE", "MARK", "DARKNESS",
                "SLAM", "STRIKE", "CLEAVE", "MULTI_STRIKE",
                "STAB", "LEAP_SLAM", "FISSURE", "SHIELD", "WHIRL", "WHIRLING_ASSAULT",
                "WHIRL_SLASH", "BELL", "DASH_STRIKE", "DASH", "WIND", "KNIVES", "FLICKER",
                "SPEAR_THRUST", "SHIELD_THROW"):
        # 지대·부적 주문은 지팡이를 짚고 시전한다 (근접 무기로 쓰는 기술은 위에서 이미 갈렸다).
        return "SWORD" if form in ("STRIKE", "CLEAVE", "MULTI_STRIKE", "SLAM", "LEAP_SLAM",
                                   "FISSURE", "WHIRL", "WHIRLING_ASSAULT", "WHIRL_SLASH",
                                   "BELL", "DASH_STRIKE", "DASH", "WIND") else "NONE"
    if "주문" in tags or form in ("PROJECTILE", "CHAOS_BOLT", "CHAIN", "ELEMENT_NOVA",
                                  "ELEMENT_BURST", "SKY_STRIKE", "LIGHTNING_STRIKE",
                                  "BEAM", "SPELL_ORB", "GROUND_DOT", "GROUND_RUNE",
                                  "POISON_CLOUD", "MINION", "COMMAND", "HEX_BLAST",
                                  "BLADE_VORTEX", "CHAOS_SPREAD"):
        return "STAFF"
    return "SWORD"


def classify(g):
    tags = g.get("tags") or []
    t = set(tags)
    s = g.get("summary") or ""
    name = g["name"]
    en = g["nameEn"].lower().strip()
    text = (name + " " + en + " " + s).lower()

    def has(*keys):
        return any(k in text for k in keys)

    form, minion = OVERRIDE.get(en, (None, None))
    if form:
        return form, minion

    if "소환수" in t or "반려수" in t:
        if "명령" in t:
            return "COMMAND", None
        if has("공물", "offering", "으스스한 연회", "grim feast", "희생", "sacrifice",
               "사망 시 시전", "영원한 행진", "eternal march"):
            return "SELF_BUFF", None
        return "MINION", None

    if "명령" in t:
        return "COMMAND", None
    if "징표" in t:
        return "MARK", None
    if "저주" in t or "저주를 걸" in s:
        return "CURSE", None
    if "저주를 기폭" in s:
        return "HEX_BLAST", None

    if "덫" in t:
        return "TRAP", None
    if "토템" in t:
        return "TOTEM", None
    if "함성" in t and "형태 변환" not in t:
        return "CRY", None
    if "깃발" in t:
        return "BANNER", None

    if "형태 변환" in t:
        if "곰" in t:
            return ("SLAM" if "강타" in t else "BEAR"), None
        if "늑대인간" in t:
            return ("LEAP_SLAM" if has("도약", "leap") else "WOLF"), None
        if "와이번" in t:
            if has("기름"):
                return "OIL", None
            return ("GRENADE" if "유탄" in t else "WYVERN"), None
        return "SELF_BUFF", None

    if "근접" in t:
        if "강타" in t or "슬램" in s:
            if "이동 전용" in t or has("도약", "leap", "공중으로"):
                return "LEAP_SLAM", None
            if has("균열", "틈") or "지속형" in t:
                return "FISSURE", None
            return "SLAM", None
        if "창" in s:
            return "SPEAR_THRUST", None
        if "육척봉" in s:
            return "STAFF_SPIN", None
        if "방패" in s:
            return "SHIELD", None
        if "도리깨" in s:
            return "FLAIL", None
        if "주먹" in s or "비무장" in s:
            return "UNARMED", None
        if "도끼" in s:
            return "CLEAVE", None
        if "단검" in s or "클로" in s:
            return "STAB", None
        if "투사체" in t:
            return "SPEAR_THROW", None
        if has("세 번", "여섯 번", "연속", "연타"):
            return "MULTI_STRIKE", None
        return "STRIKE", None

    if "탄약" in t:
        if "유탄" in t:
            return "GRENADE", None
        if has("파편", "볼트를", "연사", "포화"):
            return "CROSSBOW_VOLLEY", None
        return "CROSSBOW", None

    if "유탄" in t:
        return "GRENADE", None

    if "투사체" in t:
        if "공격" in t and has("화살", "활"):
            if "지속형" in t or ("공중" in s and has("비처럼", "쏟아")):
                return "ARROW_RAIN", None
            if "연쇄" in t:
                return "CHAIN", None
            return "BOW", None
        if "주문" in t:
            if "연쇄" in t:
                return "CHAIN", None
            if "지속형" in t and has("보주", "orb"):
                return "SPELL_ORB", None
            return "PROJECTILE", None
        return "PROJECTILE", None

    if "집중 유지" in t:
        return "BEAM", None
    if "폭발" in t:
        return "ELEMENT_BURST", None
    if "주문" in t and "효과 범위" in t:
        return "ELEMENT_NOVA", None
    if "오라" in t:
        return "AURA", None
    if "버프" in t or "유지형" in t or "발동" in t or "메타" in t or "기원" in t:
        return "SELF_BUFF", None
    if "이동 전용" in t:
        return "DASH", None
    if "공격" in t:
        return "STRIKE", None
    return "SELF_BUFF", None


def rows():
    root = json.loads(CATALOG.read_text())
    out = []
    for g in root["items"]:
        if g.get("cat") != "skill_gem":
            continue
        form, minion = classify(g)
        el = element_of(g)
        weapon = weapon_of(g, form)
        out.append(
            dict(
                name=g["name"],
                en=g["nameEn"],
                tags=",".join(g.get("tags") or []),
                element=el,
                form=form,
                weapon=weapon,
                minion=minion or "-",
            )
        )
    return out


def main():
    data = rows()
    tsV = ROOT / ".cache/motion/classified.tsv"
    tsV.write_text(
        "\n".join(
            f"{r['name']}\t{r['en']}\t{r['tags']}\t{r['element']}\t{r['form']}\t{r['weapon']}\t{r['minion']}"
            for r in data
        )
    )
    print("총", len(data))
    print("속성", Counter(r["element"] for r in data).most_common())
    print("형태", Counter(r["form"] for r in data).most_common())
    if len(sys.argv) > 1 and sys.argv[1] == "dump":
        for r in data:
            print("\t".join(r.values()))
    if len(sys.argv) > 1 and sys.argv[1] == "kotlin":
        for r in data:
            key = r["en"].replace('"', '\\"')
            print(
                f'        "{key}" to GemLook("{r["element"]}", "{r["form"]}", "{r["weapon"]}", "{r["minion"]}"),'
            )


if __name__ == "__main__":
    main()
