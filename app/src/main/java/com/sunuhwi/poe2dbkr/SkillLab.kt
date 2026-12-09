package com.sunuhwi.poe2dbkr

import java.util.Locale

/**
 * 스킬 랩 — 인게임 스킬 창처럼 무기 하나와 스킬 젬·보조 젬만으로 DPS를 계산한다.
 *
 * 선우휘님 요청(2026-12-09):
 *  - 무기는 흰색 일반 베이스와 고유 무기만 고른다 (마법·희귀는 옵션에 따라 차이가 커서 뺀다).
 *  - 스킬 칸마다 고른 무기를 착용한 상태의 DPS를 인게임처럼 보여 주고,
 *    보조 젬을 끼우면 늘고 주는 수치를 같이 보여 준다.
 *  - 힘·민첩·지능은 0으로 통일한다. 다른 방어구·장신구·패시브도 없다.
 *    (스탯으로 오르는 생명력·정확도·무기 피해 보정이 하나도 없는 상태의 값이다.)
 *
 * 계산에 쓰는 자료는 앱이 받아 둔 카탈로그(poe2db_kr.json)뿐이다.
 *  - 무기: `물리 피해: 6-9`·`초당 공격 횟수: 1.45`·`치명타 명중 확률: 5%` 같은 기본 수치와
 *    유니크의 옵션 줄(추가 피해·공격 속도·치명타·주문 피해·스킬 레벨…).
 *  - 스킬 젬: `(1—20)~(13—386) 번개 피해` 같은 레벨별 피해와 `공격 피해: 78%`(피해 효과),
 *    `물리 피해의 80%를 번개 피해로 전환` 같은 전환.
 *  - 보조 젬: `... 피해 30% 증폭`, `... 공격 속도 20% 증가`, `... %를 추가 냉기 피해로 획득`.
 *
 * 게임 자료에 없는 값(주문 시전 시간, 일부 스킬의 피해 효과)은 표준값을 쓰고,
 * [SlotDps.lines]에 "표준값"이라고 적어 화면에서 근거를 볼 수 있게 한다.
 * DPS에 넣을 수 없는 옵션(소환수 스킬 레벨, 기절 축적 등)은 [Weapon.ignored]·[Support.ignored]에 남긴다.
 */
object SkillLab {

    /** 힘·민첩·지능은 0으로 통일한다 (사용자 요청). */
    const val STR = 0
    const val DEX = 0
    const val INT = 0

    /** 스킬 젬 레벨 — 카탈로그 수치가 1~20레벨 구간이라 20레벨 값을 쓴다. */
    const val GEM_LEVEL = 20

    /** 기본 치명타 확률·배율 (앱 다른 화면과 같은 값) */
    const val BASE_CRIT_CHANCE = 5.0
    const val BASE_CRIT_MULTI = 150.0

    /** 보조 젬 칸 수 (인게임 스킬 하나에 붙는 보조 젬 자리) */
    const val SUPPORT_SLOTS = 5

    /** 스킬 칸 수 */
    const val SKILL_SLOTS = 6

    // ------------------------------------------------------------------ 피해 속성

    enum class Bucket(val label: String) {
        PHYSICAL("물리"), FIRE("화염"), COLD("냉기"), LIGHTNING("번개"), CHAOS("카오스");

        val elemental: Boolean get() = this == FIRE || this == COLD || this == LIGHTNING

        companion object {
            fun ofLabel(label: String): Bucket? = values().firstOrNull { it.label == label }
        }
    }

    /** 옵션이 미치는 피해 범위 */
    enum class Scope(val label: String) {
        ALL("전체"), ELEMENTAL("원소"), PHYSICAL("물리"), FIRE("화염"), COLD("냉기"),
        LIGHTNING("번개"), CHAOS("카오스");

        fun covers(bucket: Bucket): Boolean = when (this) {
            ALL -> true
            ELEMENTAL -> bucket.elemental
            PHYSICAL -> bucket == Bucket.PHYSICAL
            FIRE -> bucket == Bucket.FIRE
            COLD -> bucket == Bucket.COLD
            LIGHTNING -> bucket == Bucket.LIGHTNING
            CHAOS -> bucket == Bucket.CHAOS
        }

        companion object {
            /** 줄에 적힌 속성 낱말로 범위를 고른다 — 없으면 전체 */
            fun ofText(text: String): Scope = when {
                text.contains("원소") -> ELEMENTAL
                text.contains("물리") -> PHYSICAL
                text.contains("화염") -> FIRE
                text.contains("냉기") -> COLD
                text.contains("번개") -> LIGHTNING
                text.contains("카오스") -> CHAOS
                else -> ALL
            }
        }
    }

    enum class ModKind { MORE, LESS, INCREASED, REDUCED }

    /** 피해에 거는 한 줄짜리 수정자 — 증폭(more)·감폭(less)은 곱하고, 증가·감소는 더한다. */
    data class DamageMod(val kind: ModKind, val scope: Scope, val value: Double) {
        fun apply(base: Double): Double = when (kind) {
            ModKind.MORE -> base * (1.0 + value / 100.0)
            ModKind.LESS -> base * (1.0 - value / 100.0).coerceAtLeast(0.0)
            ModKind.INCREASED -> base
            ModKind.REDUCED -> base
        }

        val label: String
            get() = when (kind) {
                ModKind.MORE -> "${scope.label} 피해 ${fmt(value)}% 증폭"
                ModKind.LESS -> "${scope.label} 피해 ${fmt(value)}% 감폭"
                ModKind.INCREASED -> "${scope.label} 피해 ${signed(value)}% 증가"
                ModKind.REDUCED -> "${scope.label} 피해 ${signed(-value)}%"
            }
    }

    data class Range(val low: Double, val high: Double) {
        val mid: Double get() = (low + high) / 2.0
        operator fun plus(other: Range) = Range(low + other.low, high + other.high)
    }

    /** 스킬 젬의 레벨별 피해 — 1레벨 값과 20레벨 값 사이를 선형으로 잇는다. */
    data class LevelDamage(
        val bucket: Bucket,
        val low1: Double,
        val low20: Double,
        val high1: Double,
        val high20: Double,
        /** 1초마다 주는 지속 피해인지 */
        val perSecond: Boolean = false,
    ) {
        fun lowAt(level: Int): Double = interpolate(low1, low20, level)
        fun highAt(level: Int): Double = interpolate(high1, high20, level)
        fun rangeAt(level: Int) = Range(lowAt(level), highAt(level))

        private fun interpolate(from: Double, to: Double, level: Int): Double {
            if (level <= 1) return from
            // 20레벨을 넘으면 1~20레벨 기울기를 그대로 이어 붙인다 (주문 스킬 레벨 +3 같은 옵션).
            val step = (to - from) / 19.0
            return from + step * (level - 1)
        }
    }

    // ------------------------------------------------------------------ 무기

    data class Weapon(
        val id: String,
        val name: String,
        val nameEn: String,
        val unique: Boolean,
        /** 유니크면 베이스 타입, 흰색이면 자기 이름 */
        val baseName: String,
        val typeLabel: String,
        val type: WeaponVisualType,
        val damage: Map<Bucket, Range>,
        val added: Map<Bucket, Range>,
        val mods: List<DamageMod>,
        val aps: Double,
        val attackSpeedPct: Double,
        val castSpeedPct: Double,
        val critChance: Double,
        val critChancePct: Double,
        val critMultiPct: Double,
        val spellDamagePct: Double,
        val skillLevel: Int,
        val spellSkillLevel: Int,
        val icon: String,
        /** 화면에 보여 줄 옵션 줄 */
        val lines: List<String>,
        /** DPS에 넣은 옵션 */
        val applied: List<String>,
        /** DPS에 넣지 못한 옵션 */
        val ignored: List<String>,
    ) {
        val flatDamage: Double get() = damage.values.sumOf { it.mid } + added.values.sumOf { it.mid }
    }

    // ------------------------------------------------------------------ 스킬

    data class Skill(
        val id: String,
        val name: String,
        val nameEn: String,
        val icon: String,
        val tags: List<String>,
        val meta: String,
        val stats: List<String>,
        val attack: Boolean,
        val spell: Boolean,
        /** 공격 피해 효과 (%). 자료에 없으면 100 */
        val effectiveness: Double,
        val effectivenessKnown: Boolean,
        val damage: List<LevelDamage>,
        val conversion: Map<Bucket, Double>,
        /** 전환 원본 속성 (예: 물리 피해의 80%를 번개로 → 물리) */
        val convertsFrom: Set<Bucket>,
        val critChance: Double,
        val addedCastTime: Double,
        val profile: SkillProfile,
        val notes: List<String>,
    ) {
        val isMinion: Boolean get() = "소환수" in tags || profile.minionKey != null

        /**
         * 이 스킬이 다룰 수 있는 피해 속성.
         * 태그에 적힌 속성 + 전환해 오는 속성, 공격 스킬은 무기 피해(물리)까지.
         * 보조 젬이 스킬에 붙는지 판단하는 데 쓴다 (물리 보조는 번개 화살의 물리 몫에도 붙는다).
         */
        fun damageTypes(): Set<Bucket> {
            val types = LinkedHashSet<Bucket>()
            tags.forEach { tag -> Bucket.ofLabel(tag)?.let { types += it } }
            types += conversion.keys
            types += convertsFrom
            if (attack) types += Bucket.PHYSICAL
            return types
        }
    }

    // ------------------------------------------------------------------ 보조 젬

    data class Support(
        val id: String,
        val name: String,
        val nameEn: String,
        val icon: String,
        val tags: List<String>,
        val meta: String,
        val stats: List<String>,
        val mods: List<DamageMod>,
        val gainAs: Map<Bucket, Double>,
        /** 피해를 아예 없애는 속성 (예: '원소 피해 없음') */
        val removes: Set<Scope>,
        val attackSpeedPct: Double,
        val castSpeedPct: Double,
        val skillSpeedPct: Double,
        val critChancePct: Double,
        val critMultiPct: Double,
        val addedProjectiles: Int,
        val notes: List<String>,
        val ignored: List<String>,
    ) {
        val changesDamage: Boolean get() = mods.isNotEmpty() || gainAs.isNotEmpty()
    }

    // ------------------------------------------------------------------ 계산 결과

    data class SlotDps(
        val dps: Double = 0.0,
        /** 보조 젬 없는 같은 구성의 DPS */
        val baseDps: Double = 0.0,
        val hit: Double = 0.0,
        val rate: Double = 0.0,
        val crit: Double = 0.0,
        val critMulti: Double = BASE_CRIT_MULTI,
        val perBucket: Map<Bucket, Double> = emptyMap(),
        /** 계산 근거 줄 — 화면 상세 창에 그대로 보여 준다 */
        val lines: List<String> = emptyList(),
        val warnings: List<String> = emptyList(),
        val supportNotes: List<String> = emptyList(),
    ) {
        /** 보조 젬으로 달라진 비율 (%). 기준이 0이면 0 */
        val deltaPct: Double
            get() = if (baseDps > 0.0) (dps / baseDps - 1.0) * 100.0 else 0.0
    }

    // ------------------------------------------------------------------ 숫자 읽기

    /** `(10—14)~(16—20)` 처럼 두 눈금이 붙은 줄 — 레벨 구간이거나 굴림 범위다. */
    private val PAIR_ROLL = Regex("""\(\s*([\d.]+)\s*[—–]\s*([\d.]+)\s*\)\s*~\s*\(\s*([\d.]+)\s*[—–]\s*([\d.]+)\s*\)""")

    /** `(30—50)` 한 눈금 (굴림 범위) */
    private val SINGLE_ROLL = Regex("""\(\s*([\d.]+)\s*[—–]\s*([\d.]+)\s*\)""")

    /** `6-9` · `1~3` 처럼 붙여 쓴 범위 */
    private val DASH_PAIR = Regex("""([\d.]+)\s*[-~]\s*([\d.]+)""")

    private val PLAIN_NUMBER = Regex("""([\d.]+)""")

    private val PERCENT = Regex("""([\d.]+)\s*%""")

    /** 유니크 옵션 굴림 범위의 가운데 값 */
    fun rollMid(text: String): Double? = rollRange(text)?.mid

    fun rollRange(text: String): Range? {
        PAIR_ROLL.find(text)?.let { m ->
            val a = m.groupValues[1].toDoubleOrNull() ?: return null
            val b = m.groupValues[2].toDoubleOrNull() ?: return null
            val c = m.groupValues[3].toDoubleOrNull() ?: return null
            val d = m.groupValues[4].toDoubleOrNull() ?: return null
            return Range((a + b) / 2.0, (c + d) / 2.0)
        }
        DASH_PAIR.find(text)?.let { m ->
            val a = m.groupValues[1].toDoubleOrNull() ?: return null
            val b = m.groupValues[2].toDoubleOrNull() ?: return null
            return Range(a, b)
        }
        SINGLE_ROLL.find(text)?.let { m ->
            val a = m.groupValues[1].toDoubleOrNull() ?: return null
            val b = m.groupValues[2].toDoubleOrNull() ?: return null
            val mid = (a + b) / 2.0
            return Range(mid, mid)
        }
        PLAIN_NUMBER.find(text)?.let { m ->
            val v = m.groupValues[1].toDoubleOrNull() ?: return null
            return Range(v, v)
        }
        return null
    }

    fun percentOf(text: String): Double? = PERCENT.find(text)?.groupValues?.get(1)?.toDoubleOrNull()

    // ------------------------------------------------------------------ 무기 만들기

    /** 무기로 쓰는 베이스 타입 이름들 (방패·집중구·화살통·부적·덫은 뺀다) */
    private val WEAPON_TYPES = mapOf(
        "활" to WeaponVisualType.BOW,
        "쇠뇌" to WeaponVisualType.CROSSBOW,
        "창" to WeaponVisualType.SPEAR,
        "육척봉" to WeaponVisualType.QUARTERSTAFF,
        "단검" to WeaponVisualType.DAGGER,
        "클로" to WeaponVisualType.CLAW,
        "도리깨" to WeaponVisualType.FLAIL,
        "한손 검" to WeaponVisualType.SWORD,
        "양손 검" to WeaponVisualType.SWORD,
        "한손 도끼" to WeaponVisualType.AXE,
        "양손 도끼" to WeaponVisualType.AXE,
        "한손 철퇴" to WeaponVisualType.MACE,
        "양손 철퇴" to WeaponVisualType.MACE,
        "지팡이" to WeaponVisualType.STAFF,
        "마법봉" to WeaponVisualType.WAND,
        "셉터" to WeaponVisualType.SCEPTRE,
    )

    /** 카탈로그의 `무기`·`유니크 아이템`에서 무기 목록을 만든다. 흰색 베이스가 먼저, 그다음 고유. */
    fun weapons(items: List<CatalogItem>): List<Weapon> {
        val bases = items.filter { it.cat == "weapon" }.mapNotNull { baseWeapon(it) }
        val byName = bases.associateBy { it.name }
        val uniques = items
            .filter { it.cat == "unique" && "무기" in it.tags }
            .mapNotNull { uniqueWeapon(it, byName[it.meta]) }
        return bases + uniques
    }

    private fun baseWeapon(item: CatalogItem): Weapon? {
        val label = item.tags.firstOrNull().orEmpty()
        val type = WEAPON_TYPES[label] ?: return null
        val damage = LinkedHashMap<Bucket, Range>()
        var crit = 0.0
        var aps = 0.0
        // 요약과 옵션 줄이 같은 정보를 두 번 줄 때가 있어 처음 값만 쓴다.
        val lines = (item.summary.split("·").map { it.trim() } + item.stats).filter { it.isNotBlank() }
        for (line in lines) {
            val typed = Regex("""^(물리|화염|냉기|번개|카오스)\s*피해\s*:\s*(.+)$""").find(line)
            if (typed != null) {
                val bucket = Bucket.ofLabel(typed.groupValues[1]) ?: continue
                rollRange(typed.groupValues[2])?.let { damage.putIfAbsent(bucket, it) }
                continue
            }
            if (line.startsWith("치명타 명중 확률")) {
                if (crit == 0.0) percentOf(line)?.let { crit = it }
                continue
            }
            if (line.startsWith("초당 공격 횟수") && aps == 0.0) {
                PLAIN_NUMBER.find(line.substringAfter(":", line))?.groupValues?.get(1)
                    ?.toDoubleOrNull()?.let { aps = it }
            }
        }
        return Weapon(
            id = item.url,
            name = item.name,
            nameEn = item.nameEn,
            unique = false,
            baseName = item.name,
            typeLabel = label,
            type = type,
            damage = damage,
            added = emptyMap(),
            mods = emptyList(),
            aps = aps,
            attackSpeedPct = 0.0,
            castSpeedPct = 0.0,
            critChance = if (crit > 0) crit else BASE_CRIT_CHANCE,
            critChancePct = 0.0,
            critMultiPct = 0.0,
            spellDamagePct = 0.0,
            skillLevel = 0,
            spellSkillLevel = 0,
            icon = item.icon,
            lines = item.stats.ifEmpty { lines },
            applied = emptyList(),
            ignored = emptyList(),
        )
    }

    private fun uniqueWeapon(item: CatalogItem, base: Weapon?): Weapon? {
        // 베이스 타입은 `meta`(예: "목재 곤봉")에 적혀 있다. 베이스를 못 찾으면 무기로 치지 않는다.
        val baseWeapon = base ?: return null
        val added = LinkedHashMap<Bucket, Range>()
        val mods = ArrayList<DamageMod>()
        var attackSpeed = 0.0
        var castSpeed = 0.0
        var critFlat = 0.0
        var critPct = 0.0
        var critMulti = 0.0
        var spellDamage = 0.0
        var skillLevel = 0
        var spellLevel = 0
        val applied = ArrayList<String>()
        val ignoredList = ArrayList<String>()
        val typePrefix = Regex("""^(물리|화염|냉기|번개|카오스)\s*피해""")

        for (raw in item.stats) {
            val text = raw.replace("\u00A0", " ").trim()
            if (text.isEmpty()) continue
            val bucket = typePrefix.find(text)?.groupValues?.get(1)?.let { Bucket.ofLabel(it) }
            val value = rollMid(text)
            val pctValue = percentOf(text) ?: 0.0
            val up = text.contains("% 증가") || text.contains("% 증폭")
            val down = text.contains("% 감소") || text.contains("% 감폭")

            when {
                // 추가 피해 — 무기 기본 피해에 더한다
                bucket != null && text.contains("추가") -> {
                    val range = rollRange(text)
                    if (range != null) {
                        added[bucket] = (added[bucket] ?: Range(0.0, 0.0)) + range
                        applied += text
                    } else {
                        ignoredList += text
                    }
                }
                // 속성별 피해 % 증가/감소
                bucket != null && (up || down) -> {
                    val signed = if (down) -pctValue else pctValue
                    mods += DamageMod(if (down) ModKind.REDUCED else ModKind.INCREASED, Scope.ofText(bucket.label), signed)
                    applied += text
                }
                text.contains("공격 속도") && (up || down) -> {
                    attackSpeed += if (down) -pctValue else pctValue
                    applied += text
                }
                text.contains("시전 속도") && (up || down) -> {
                    castSpeed += if (down) -pctValue else pctValue
                    applied += text
                }
                text.contains("주문 피해") && (up || down) -> {
                    spellDamage += if (down) -pctValue else pctValue
                    applied += text
                }
                // 치명타 배율이 치명타 확률보다 좁은 조건이라 먼저 본다
                text.contains("치명타 피해") || text.contains("치명타 배율") -> {
                    critMulti += value ?: 0.0
                    applied += text
                }
                text.contains("치명타") && up -> {
                    critPct += pctValue
                    applied += text
                }
                text.contains("치명타") -> {
                    critFlat += value ?: 0.0
                    applied += text
                }
                text.contains("주문") && text.contains("스킬 레벨") -> {
                    spellLevel += (value ?: 0.0).toInt()
                    applied += text
                }
                text.contains("소환수") && text.contains("스킬 레벨") -> {
                    ignoredList += text // 소환수 피해는 플레이어 DPS가 아니다
                }
                text.contains("스킬 레벨") -> {
                    skillLevel += (value ?: 0.0).toInt()
                    applied += text
                }
                text.contains("피해") && (up || down) -> {
                    val signed = if (down) -pctValue else pctValue
                    mods += DamageMod(if (down) ModKind.REDUCED else ModKind.INCREASED, Scope.ALL, signed)
                    applied += text
                }
                else -> ignoredList += text
            }
        }

        return baseWeapon.copy(
            id = item.url,
            name = item.name,
            nameEn = item.nameEn,
            unique = true,
            baseName = baseWeapon.name,
            icon = item.icon.ifBlank { baseWeapon.icon },
            added = added,
            mods = mods,
            attackSpeedPct = attackSpeed,
            castSpeedPct = castSpeed,
            critChance = baseWeapon.critChance + critFlat,
            critChancePct = critPct,
            critMultiPct = critMulti,
            spellDamagePct = spellDamage,
            skillLevel = skillLevel,
            spellSkillLevel = spellLevel,
            lines = item.stats,
            applied = applied,
            ignored = ignoredList,
        )
    }

    // ------------------------------------------------------------------ 스킬 만들기

    private val PAIR_DAMAGE = Regex(
        """\(\s*([\d.]+)\s*[—–]\s*([\d.]+)\s*\)\s*~\s*\(\s*([\d.]+)\s*[—–]\s*([\d.]+)\s*\)\s*(물리|화염|냉기|번개|카오스)\s*피해"""
    )
    private val SINGLE_DAMAGE = Regex(
        """\(\s*([\d.]+)\s*[—–]\s*([\d.]+)\s*\)\s*(?:의\s*)?(물리|화염|냉기|번개|카오스)\s*피해"""
    )
    private val CONVERSION = Regex(
        """(물리|화염|냉기|번개|카오스)\s*피해의\s*([\d.]+)%를\s*(물리|화염|냉기|번개|카오스)\s*피해로\s*전환"""
    )

    /** 스킬 젬 전체 — 정신력 젬·메타 젬도 들어 있으니 화면에서 걸러 쓴다. */
    fun skills(items: List<CatalogItem>): List<Skill> =
        items.filter { it.cat == "skill_gem" }.map { skill(it) }

    /** 물리 무기를 쓰는 스킬 동작 — 태그에 '공격'이 빠진 스킬(회오리바람 등)도 공격으로 본다 */
    private val ATTACK_WEAPONS = setOf(
        WeaponVisualType.BOW, WeaponVisualType.CROSSBOW, WeaponVisualType.QUARTERSTAFF,
        WeaponVisualType.SPEAR, WeaponVisualType.SWORD, WeaponVisualType.AXE,
        WeaponVisualType.MACE, WeaponVisualType.DAGGER, WeaponVisualType.CLAW,
        WeaponVisualType.FLAIL, WeaponVisualType.SHIELD,
    )

    fun skill(item: CatalogItem): Skill {
        val tags = item.tags
        val profile = SkillProfiles.ofNames(item.nameEn, item.name, tags, item.summary)
        val spell = "주문" in tags
        // 카탈로그 태그에 '공격'이 빠진 공격 스킬이 있다 (회오리바람: 근접·타격·집중 유지).
        // 메타의 '공격 피해: N%'나 사용 무기가 물리 무기면 공격 스킬로 본다.
        val attack = "공격" in tags || item.meta.contains("공격 피해") ||
            (!spell && profile.weapon in ATTACK_WEAPONS)
        val damage = ArrayList<LevelDamage>()
        var crit = 0.0
        var castTime = 0.0
        val conversion = LinkedHashMap<Bucket, Double>()
        val convertsFrom = LinkedHashSet<Bucket>()
        for (raw in item.stats) {
            val text = raw.replace("\u00A0", " ").trim()
            val pair = PAIR_DAMAGE.find(text)
            if (pair != null) {
                val bucket = Bucket.ofLabel(pair.groupValues[5])
                if (bucket != null) {
                    val line = LevelDamage(
                        bucket = bucket,
                        low1 = pair.groupValues[1].toDouble(),
                        low20 = pair.groupValues[2].toDouble(),
                        high1 = pair.groupValues[3].toDouble(),
                        high20 = pair.groupValues[4].toDouble(),
                        perSecond = text.contains("1초마다") || text.contains("초당"),
                    )
                    // poe2db 설명에 같은 피해 줄이 두 번 적힌 젬이 있다 (화염구) — 한 번만 센다
                    if (damage.none { it == line }) damage += line
                }
            } else {
                val single = SINGLE_DAMAGE.find(text)
                if (single != null) {
                    val bucket = Bucket.ofLabel(single.groupValues[3])
                    if (bucket != null) {
                        val low1 = single.groupValues[1].toDouble()
                        val low20 = single.groupValues[2].toDouble()
                        val line = LevelDamage(
                            bucket = bucket,
                            low1 = low1,
                            low20 = low20,
                            high1 = low1,
                            high20 = low20,
                            perSecond = text.contains("1초마다") || text.contains("초당"),
                        )
                        if (damage.none { it == line }) damage += line
                    }
                }
            }
            CONVERSION.find(text)?.let { m ->
                val to = Bucket.ofLabel(m.groupValues[3])
                Bucket.ofLabel(m.groupValues[1])?.let { convertsFrom += it }
                if (to != null) conversion[to] = (conversion[to] ?: 0.0) + m.groupValues[2].toDouble()
            }
            if (text.startsWith("치명타 명중 확률")) percentOf(text)?.let { crit = it }
            if (text.contains("총 시전 시간")) {
                Regex("""\+([\d.]+)\s*초""").find(text)?.groupValues?.get(1)?.toDoubleOrNull()
                    ?.let { castTime += it }
            }
        }
        val eff = Regex("""공격 피해:\s*([\d.]+)%""").find(item.meta)?.groupValues?.get(1)?.toDoubleOrNull()
        val notes = ArrayList<String>()
        if (attack && eff == null) notes += "피해 효과가 자료에 없어 100%로 계산"
        if (damage.isEmpty() && !attack) notes += "젬 설명에 피해 수치가 없어 DPS를 낼 수 없음"
        return Skill(
            id = item.url,
            name = item.name,
            nameEn = item.nameEn,
            icon = item.icon,
            tags = tags,
            meta = item.meta,
            stats = item.stats,
            attack = attack,
            spell = spell,
            effectiveness = eff ?: 100.0,
            effectivenessKnown = eff != null,
            damage = damage,
            conversion = conversion,
            convertsFrom = convertsFrom,
            critChance = if (crit > 0) crit else BASE_CRIT_CHANCE,
            addedCastTime = castTime,
            profile = profile,
            notes = notes,
        )
    }

    // ------------------------------------------------------------------ 보조 젬 만들기

    val DAMAGE_TAGS = setOf("물리", "화염", "냉기", "번개", "카오스", "원소")

    private val GAIN_AS = Regex("""피해의\s*([\d.]+)%를\s*추가\s*(물리|화염|냉기|번개|카오스)\s*피해로""")

    fun supports(items: List<CatalogItem>): List<Support> =
        items.filter { it.cat == "support_gem" }.map { support(it) }

    fun support(item: CatalogItem): Support {
        val mods = ArrayList<DamageMod>()
        val gain = LinkedHashMap<Bucket, Double>()
        val removes = LinkedHashSet<Scope>()
        val notes = ArrayList<String>()
        val ignoredList = ArrayList<String>()
        var attackSpeed = 0.0
        var castSpeed = 0.0
        var skillSpeed = 0.0
        var critPct = 0.0
        var critMulti = 0.0
        var projectiles = 0

        for (raw in item.stats) {
            val text = raw.replace("\u00A0", " ").trim()
            if (text.isEmpty()) continue
            val value = rollMid(text)
            val pctValue = percentOf(text) ?: 0.0
            val up = text.contains("% 증가") || text.contains("% 증폭")
            val down = text.contains("% 감소") || text.contains("% 감폭")

            // 피해 종류를 없애는 줄 ("보조 대상 스킬로 주는 원소 피해 없음")
            if (text.contains("없음") && text.contains("피해")) {
                removes += Scope.ofText(text)
                notes += text
                continue
            }
            // '피해의 N%를 추가 X 피해로 획득'
            val gainMatch = GAIN_AS.find(text)
            if (gainMatch != null) {
                val bucket = Bucket.ofLabel(gainMatch.groupValues[2])
                if (bucket != null) {
                    gain[bucket] = (gain[bucket] ?: 0.0) + gainMatch.groupValues[1].toDouble()
                    notes += text
                } else {
                    ignoredList += text
                }
                continue
            }
            when {
                text.contains("공격 속도") && (up || down) -> {
                    attackSpeed += if (down) -pctValue else pctValue
                    notes += text
                }
                text.contains("시전 속도") && (up || down) -> {
                    castSpeed += if (down) -pctValue else pctValue
                    notes += text
                }
                text.contains("스킬 속도") && (up || down) -> {
                    skillSpeed += if (down) -pctValue else pctValue
                    notes += text
                }
                text.contains("치명타") && text.contains("피해") -> {
                    critMulti += value ?: 0.0
                    notes += text
                }
                text.contains("치명타") && (up || text.contains("+")) -> {
                    critPct += percentOf(text) ?: value ?: 0.0
                    notes += text
                }
                text.contains("투사체") && text.contains("추가") -> {
                    projectiles += (value ?: 0.0).toInt()
                    notes += text
                }
                (up || down) && text.contains("피해") -> {
                    val kind = when {
                        text.contains("증폭") -> ModKind.MORE
                        text.contains("감폭") -> ModKind.LESS
                        text.contains("증가") -> ModKind.INCREASED
                        else -> ModKind.REDUCED
                    }
                    mods += DamageMod(kind, Scope.ofText(text), if (kind == ModKind.REDUCED) -pctValue else pctValue)
                    notes += text
                }
                else -> ignoredList += text
            }
        }

        return Support(
            id = item.url,
            name = item.name,
            nameEn = item.nameEn,
            icon = item.icon,
            tags = item.tags,
            meta = item.meta,
            stats = item.stats,
            mods = mods,
            gainAs = gain,
            removes = removes,
            attackSpeedPct = attackSpeed,
            castSpeedPct = castSpeed,
            skillSpeedPct = skillSpeed,
            critChancePct = critPct,
            critMultiPct = critMulti,
            addedProjectiles = projectiles,
            notes = notes,
            ignored = ignoredList,
        )
    }

    /**
     * 이 보조 젬을 그 스킬에 끼울 수 있는지.
     * null이면 적용, 아니면 화면에 보여 줄 이유.
     */
    fun mismatch(support: Support, skill: Skill): String? {
        val tags = skill.tags.toSet()
        val sTags = support.tags.toSet()
        val types = skill.damageTypes()
        for (type in DAMAGE_TAGS) {
            if (type !in sTags) continue
            if (type == "원소") {
                if (types.none { it.elemental }) return "원소 피해 스킬이 아님"
            } else {
                val bucket = Bucket.ofLabel(type)
                if (bucket != null && bucket !in types) return "${type} 스킬이 아님"
            }
        }
        if ("근접" in sTags && "근접" !in tags) return "근접 스킬이 아님"
        if ("투사체" in sTags && "투사체" !in tags) return "투사체 스킬이 아님"
        if ("주문" in sTags && "주문" !in tags) return "주문 스킬이 아님"
        if ("공격" in sTags && "공격" !in tags) return "공격 스킬이 아님"
        if ("효과 범위" in sTags && "효과 범위" !in tags) return "범위 스킬이 아님"
        if ("지속시간" in sTags && "지속시간" !in tags) return "지속시간 스킬이 아님"
        if ("소환수" in sTags && "소환수" !in tags) return "소환수 스킬이 아님"
        return null
    }

    // ------------------------------------------------------------------ DPS

    /** 무기 없이는 계산할 수 없는 스킬(공격)인지 */
    fun needsWeapon(skill: Skill): Boolean = skill.attack && !skill.spell

    // ------------------------------------------------------------------ 무기 호환

    /** 무기가 두 손인지 — 표에 적힌 `양손 …`을 먼저 믿고, 없으면 무기 종류로 판단한다 */
    fun isTwoHanded(weapon: Weapon): Boolean =
        weapon.typeLabel.startsWith("양손") || WeaponTypes.isTwoHanded(weapon.type)

    /**
     * 이 스킬을 그 무기로 쓸 수 없는 이유. 쓸 수 있으면 null.
     *
     * 무기를 아직 고르지 않았으면(무기 없음 = 맨손) 막지 않는다 — 스킬을 먼저 고르고
     * 그 스킬에 맞는 무기를 고르는 순서도 있기 때문이다. 무기를 들면 그때부터
     * [SkillWeaponNeeds]의 요구 무기로 판정한다.
     */
    fun blockReason(skill: Skill, weapon: Weapon?): String? {
        if (weapon == null) return null
        val need = SkillWeaponNeeds.of(skill)
        return if (need.allows(weapon.type, isTwoHanded(weapon))) null else "${need.label} 필요"
    }

    /** 장착한 스킬 중 그 무기로 쓸 수 없는 스킬 이름 — 무기 고르기 창의 사유에 쓴다 */
    fun blockedSkillNames(weapon: Weapon, skills: List<Skill>): List<String> {
        val blocked = LinkedHashSet<String>()
        skills.forEach { skill -> if (blockReason(skill, weapon) != null) blocked += skill.name }
        return blocked.toList()
    }

    /** 고르기 목록 차례 — 쓸 수 있는 스킬을 먼저, 쓸 수 없는 스킬을 뒤에 (각 묶음 안에서는 원래 차례) */
    fun sortedForWeapon(skills: List<Skill>, weapon: Weapon?): List<Skill> =
        skills.sortedBy { if (blockReason(it, weapon) == null) 0 else 1 }

    /**
     * 스킬 칸 하나의 DPS.
     *
     * @param weapon 착용 무기 (없으면 공격 스킬은 계산하지 않는다)
     * @param skill 액티브 스킬 젬
     * @param supports 보조 젬 (중복은 화면에서 막는다. 여기서는 들어온 대로 곱한다)
     */
    fun compute(weapon: Weapon?, skill: Skill, supports: List<Support>): SlotDps {
        val warnings = ArrayList<String>()
        val applied = supports.filter { mismatch(it, skill) == null }
        supports.filter { mismatch(it, skill) != null }
            .forEach { s -> warnings += "${s.name}: ${mismatch(s, skill)}" }

        if (skill.isMinion) {
            return SlotDps(
                warnings = warnings + "소환수 스킬은 소환수의 피해라 플레이어 DPS로 계산하지 않습니다.",
                supportNotes = applied.map { it.name },
            )
        }
        return if (skill.attack && !skill.spell) {
            attackDps(weapon, skill, applied, warnings)
        } else {
            spellDps(weapon, skill, applied, warnings)
        }
    }

    /** 여러 보조 젬의 증폭·감폭·증가·감소를 한 속성에 모아 곱한다 */
    private fun bucketFactor(supports: List<Support>, weaponMods: List<DamageMod>, bucket: Bucket, extraIncreased: Double): Double {
        var inc = extraIncreased
        var mul = 1.0
        for (m in weaponMods) {
            if (!m.scope.covers(bucket)) continue
            when (m.kind) {
                ModKind.INCREASED -> inc += m.value
                ModKind.REDUCED -> inc -= m.value
                ModKind.MORE -> mul *= 1.0 + m.value / 100.0
                ModKind.LESS -> mul *= (1.0 - m.value / 100.0).coerceAtLeast(0.0)
            }
        }
        for (s in supports) {
            for (m in s.mods) {
                if (!m.scope.covers(bucket)) continue
                when (m.kind) {
                    ModKind.INCREASED -> inc += m.value
                    ModKind.REDUCED -> inc -= m.value
                    ModKind.MORE -> mul *= 1.0 + m.value / 100.0
                    ModKind.LESS -> mul *= (1.0 - m.value / 100.0).coerceAtLeast(0.0)
                }
            }
        }
        return mul * (1.0 + inc / 100.0).coerceAtLeast(0.0)
    }

    private fun removed(supports: List<Support>, bucket: Bucket): Boolean = supports.any { s ->
        s.removes.any { scope -> scope.covers(bucket) }
    }

    private fun attackDps(
        weapon: Weapon?,
        skill: Skill,
        supports: List<Support>,
        warnings: MutableList<String>,
    ): SlotDps {
        if (weapon == null) {
            return SlotDps(warnings = warnings + "무기를 고르면 DPS가 계산됩니다.")
        }
        if (weapon.flatDamage <= 0.0) {
            return SlotDps(warnings = warnings + "이 무기는 공격 피해가 없습니다(주문 무기).")
        }
        val need = SkillWeaponNeeds.of(skill)
        if (!need.allows(weapon.type, isTwoHanded(weapon))) {
            warnings += "이 스킬은 ${need.label} 무기가 필요합니다 (지금은 ${weapon.typeLabel})"
        }

        // 1) 무기 기본 피해 + 고유 추가 피해 → 피해 효과 → 물리→원소 전환
        val flat = LinkedHashMap<Bucket, Double>()
        Bucket.values().forEach { b ->
            val base = weapon.damage[b]?.mid ?: 0.0
            val extra = weapon.added[b]?.mid ?: 0.0
            if (base + extra > 0.0) flat[b] = base + extra
        }
        val eff = skill.effectiveness / 100.0

        // 2) 속성별 증가·감소·증폭을 먼저 건다 (전환 전 원래 속성 기준 — 인게임과 같은 순서)
        val beforeConvert = LinkedHashMap<Bucket, Double>()
        for (bucket in Bucket.values()) {
            val base = (flat[bucket] ?: 0.0) * eff
            if (base <= 0.0) continue
            if (removed(supports, bucket)) continue
            beforeConvert[bucket] = base * bucketFactor(supports, weapon.mods, bucket, 0.0)
        }
        // 3) 물리→원소 전환
        val bucketDmg = LinkedHashMap(convert(beforeConvert, skill.conversion))
        // 4) '피해의 N%를 추가 X 피해로 획득'
        val totalBeforeGain = bucketDmg.values.sum()
        val extra = supports.sumOf { s -> s.gainAs.values.sumOf { pct -> totalBeforeGain * pct / 100.0 } }
        val hit = totalBeforeGain + extra

        // 5) 공격 속도·치명타
        var speedPct = weapon.attackSpeedPct
        var critPct = weapon.critChancePct
        var critMultiAdd = weapon.critMultiPct
        supports.forEach { s ->
            speedPct += s.attackSpeedPct + s.skillSpeedPct
            critPct += s.critChancePct
            critMultiAdd += s.critMultiPct
        }
        val rate = weapon.aps * (1.0 + speedPct / 100.0)
        val crit = (weapon.critChance * (1.0 + critPct / 100.0)).coerceIn(0.0, 100.0)
        val critMulti = BASE_CRIT_MULTI + critMultiAdd
        val critFactor = 1.0 + (crit / 100.0) * (critMulti / 100.0 - 1.0)
        val hitsPerUse = PobCalculator.hitsPerUse(skill.name)
        val dps = hit * rate * critFactor * hitsPerUse

        val lines = ArrayList<String>()
        lines += "무기: ${weapon.name}" + if (weapon.unique) " (고유)" else " (흰색)"
        lines += "무기 피해 평균 ${fmt(weapon.flatDamage)} · 피해 효과 " +
            (if (skill.effectivenessKnown) "${fmt(skill.effectiveness)}%" else "100% (자료에 없어 표준값)")
        lines += "한 대 평균 피해 ${fmt(hit)}" + (if (extra > 0.0) " (추가 피해 ${fmt(extra)} 포함)" else "")
        lines += "공격 속도 ${fmt2(rate)}회/초 (무기 ${fmt2(weapon.aps)} × ${signed(speedPct)}%)"
        lines += "치명타 ${fmt(crit)}% · 배율 ${fmt(critMulti)}% → 기대 배수 ×${fmt2(critFactor)}"
        if (hitsPerUse > 1.0) lines += "한 번 사용에 ${fmt(hitsPerUse)}회 명중"
        if (skill.damage.isNotEmpty()) lines += "젬에 적힌 자체 피해 수치는 무기 피해에 더하지 않았습니다"
        lines += "힘 ${STR} · 민첩 ${DEX} · 지능 ${INT} 기준 (스탯 보정 없음)"
        supports.filter { it.changesDamage }.forEach { s -> lines += "보조 ${s.name}: ${describe(s)}" }

        return SlotDps(
            dps = dps,
            baseDps = if (supports.isEmpty()) dps else attackDps(weapon, skill, emptyList(), ArrayList()).dps,
            hit = hit,
            rate = rate,
            crit = crit,
            critMulti = critMulti,
            perBucket = bucketDmg,
            lines = lines,
            warnings = warnings,
            supportNotes = supports.map { it.name },
        )
    }

    private fun spellDps(
        weapon: Weapon?,
        skill: Skill,
        supports: List<Support>,
        warnings: MutableList<String>,
    ): SlotDps {
        val level = GEM_LEVEL + (weapon?.spellSkillLevel ?: 0)
        val flat = LinkedHashMap<Bucket, Double>()
        var perSecond = false
        skill.damage.forEach { d ->
            val value = d.rangeAt(level).mid
            if (value <= 0.0) return@forEach
            flat[d.bucket] = (flat[d.bucket] ?: 0.0) + value
            perSecond = perSecond || d.perSecond
        }
        if (flat.isEmpty()) {
            return SlotDps(
                warnings = warnings + "이 스킬은 젬 설명에 피해 수치가 없어 DPS를 낼 수 없습니다(버프·저주·소환 등).",
            )
        }
        val converted = LinkedHashMap(flat)
        val spellPct = weapon?.spellDamagePct ?: 0.0
        val weaponMods = weapon?.mods ?: emptyList()
        // 피해 증가·증폭을 먼저 걸고 전환한다 (인게임 순서)
        val beforeConvert = LinkedHashMap<Bucket, Double>()
        for (bucket in Bucket.values()) {
            val base = converted[bucket] ?: continue
            if (base <= 0.0) continue
            if (removed(supports, bucket)) continue
            beforeConvert[bucket] = base * bucketFactor(supports, weaponMods, bucket, spellPct)
        }
        val bucketDmg = LinkedHashMap(convert(beforeConvert, skill.conversion))
        val totalBeforeGain = bucketDmg.values.sum()
        val extra = supports.sumOf { s -> s.gainAs.values.sumOf { pct -> totalBeforeGain * pct / 100.0 } }
        val hit = totalBeforeGain + extra

        var speedPct = weapon?.castSpeedPct ?: 0.0
        var critPct = weapon?.critChancePct ?: 0.0
        var critMultiAdd = weapon?.critMultiPct ?: 0.0
        supports.forEach { s ->
            speedPct += s.castSpeedPct + s.skillSpeedPct
            critPct += s.critChancePct
            critMultiAdd += s.critMultiPct
        }
        val castTime = baseCastTime(skill) + skill.addedCastTime
        val rate = if (perSecond) (1.0 + speedPct / 100.0) else (1.0 / castTime) * (1.0 + speedPct / 100.0)
        val crit = (skill.critChance * (1.0 + critPct / 100.0)).coerceIn(0.0, 100.0)
        val critMulti = BASE_CRIT_MULTI + critMultiAdd
        val critFactor = 1.0 + (crit / 100.0) * (critMulti / 100.0 - 1.0)
        val dps = hit * rate * critFactor

        val lines = ArrayList<String>()
        lines += "스킬 젬 레벨 $level 기준 젬 피해 ${fmt(flat.values.sum())}"
        lines += if (perSecond) {
            "1초마다 주는 피해 ${fmt(hit)} · 초당 ${fmt2(rate)}회"
        } else {
            "시전 1회 피해 ${fmt(hit)} · 시전 시간 ${fmt2(castTime)}초" +
                (if (skill.addedCastTime > 0.0) " (젬 +${fmt2(skill.addedCastTime)}초)" else " (자료에 없어 표준값)")
        }
        if (!perSecond) lines += "초당 시전 ${fmt2(rate)}회 (시전 속도 ${signed(speedPct)}%)"
        lines += "치명타 ${fmt(crit)}% · 배율 ${fmt(critMulti)}%"
        if (weapon != null && (weapon.spellDamagePct != 0.0 || weapon.spellSkillLevel != 0)) {
            lines += "무기 ${weapon.name}: 주문 피해 ${signed(weapon.spellDamagePct)}% · 주문 스킬 레벨 ${signed(weapon.spellSkillLevel.toDouble())}"
        }
        lines += "힘 ${STR} · 민첩 ${DEX} · 지능 ${INT} 기준 (스탯 보정 없음)"
        supports.filter { it.changesDamage }.forEach { s -> lines += "보조 ${s.name}: ${describe(s)}" }

        return SlotDps(
            dps = dps,
            baseDps = if (supports.isEmpty()) dps else spellDps(weapon, skill, emptyList(), ArrayList()).dps,
            hit = hit,
            rate = rate,
            crit = crit,
            critMulti = critMulti,
            perBucket = bucketDmg,
            lines = lines,
            warnings = warnings,
            supportNotes = supports.map { it.name },
        )
    }

    /** 물리→원소 전환. 전환된 몫은 원래 속성에서 빠진다. */
    fun convert(flat: Map<Bucket, Double>, conversion: Map<Bucket, Double>): Map<Bucket, Double> {
        if (conversion.isEmpty()) return flat
        val out = LinkedHashMap(flat)
        for ((to, pct) in conversion) {
            if (to == Bucket.PHYSICAL) continue
            val from = out[Bucket.PHYSICAL] ?: 0.0
            if (from <= 0.0) continue
            val moved = from * (pct / 100.0)
            out[Bucket.PHYSICAL] = from - moved
            out[to] = (out[to] ?: 0.0) + moved
        }
        return out
    }

    /**
     * 주문 시전 시간의 표준값.
     * 카탈로그에는 시전 시간이 거의 없어(6종만) 형태별 표준값을 쓴다. 화면에 '표준값'이라고 적는다.
     */
    fun baseCastTime(skill: Skill): Double = when (skill.profile.form) {
        SkillForm.SLAM, SkillForm.LEAP_SLAM, SkillForm.FISSURE, SkillForm.SKY_STRIKE -> 1.2
        SkillForm.ELEMENT_BURST, SkillForm.ELEMENT_NOVA -> 0.8
        SkillForm.BEAM, SkillForm.GROUND_DOT, SkillForm.POISON_CLOUD, SkillForm.GROUND_RUNE -> 1.0
        else -> 0.75
    }

    /** 보조 젬이 실제로 무엇을 했는지 한 줄로 */
    fun describe(s: Support): String {
        val parts = ArrayList<String>()
        s.mods.forEach { parts += it.label }
        s.gainAs.forEach { (bucket, value) -> parts += "피해의 ${fmt(value)}%를 추가 ${bucket.label} 피해로 획득" }
        if (s.attackSpeedPct != 0.0) parts += "공격 속도 ${signed(s.attackSpeedPct)}%"
        if (s.castSpeedPct != 0.0) parts += "시전 속도 ${signed(s.castSpeedPct)}%"
        if (s.skillSpeedPct != 0.0) parts += "스킬 속도 ${signed(s.skillSpeedPct)}%"
        if (s.critChancePct != 0.0) parts += "치명타 확률 ${signed(s.critChancePct)}%"
        if (s.critMultiPct != 0.0) parts += "치명타 배율 ${signed(s.critMultiPct)}%"
        if (s.addedProjectiles > 0) parts += "투사체 ${s.addedProjectiles}개 추가(단일 대상 DPS에는 안 더함)"
        s.removes.forEach { parts += "${it.label} 피해 없음" }
        return if (parts.isEmpty()) "피해 수치 변화 없음" else parts.joinToString(", ")
    }

    // ------------------------------------------------------------------ 표시 도우미

    fun fmt(value: Double): String =
        if (value >= 100) String.format(Locale.KOREA, "%,.0f", value)
        else String.format(Locale.KOREA, "%.1f", value)

    fun fmt2(value: Double): String = String.format(Locale.KOREA, "%.2f", value)

    fun signed(value: Double): String =
        (if (value >= 0) "+" else "") + String.format(Locale.KOREA, "%.1f", value)

    /** 화면에 크게 쓰는 DPS 숫자 */
    fun shortDps(value: Double): String = when {
        !value.isFinite() || value <= 0.0 -> "—"
        value >= 1_000_000_000 -> String.format(Locale.KOREA, "%.1fB", value / 1_000_000_000)
        value >= 1_000_000 -> String.format(Locale.KOREA, "%.2fM", value / 1_000_000)
        else -> String.format(Locale.KOREA, "%,.0f", value)
    }
}
