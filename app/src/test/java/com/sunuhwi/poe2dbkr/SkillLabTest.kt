package com.sunuhwi.poe2dbkr

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 스킬 랩(무기 + 스킬 젬 + 보조 젬 → DPS) 검증.
 *
 * 손으로 적은 자료로 계산식 하나하나를 확인하고, 마지막에는 앱에 들어 있는
 * 실제 카탈로그(poe2db_kr.json)를 그대로 읽어 흰색 무기·고유 무기·보조 젬이
 * 빠짐없이 풀리는지 본다. 힘·민첩·지능은 0이 기준이다.
 */
class SkillLabTest {

    // ------------------------------------------------------------------ 손으로 만든 자료

    private fun item(
        name: String,
        nameEn: String = "",
        cat: String = "weapon",
        tags: List<String> = emptyList(),
        summary: String = "",
        meta: String = "",
        stats: List<String> = emptyList(),
    ) = CatalogItem(
        name = name,
        nameEn = nameEn,
        cat = cat,
        catLabel = when (cat) {
            "weapon" -> "무기"
            "unique" -> "유니크 아이템"
            "skill_gem" -> "스킬 젬"
            else -> "보조 젬"
        },
        tags = tags,
        summary = summary,
        meta = meta,
        stats = stats,
        icon = "",
        url = "https://poe2db.tw/kr/$nameEn",
    )

    private val bow = item(
        name = "조잡한 활",
        nameEn = "Crude_Bow",
        tags = listOf("활"),
        summary = "물리 피해: 6-9 · 치명타 명중 확률: 5%",
        stats = listOf("치명타 명중 확률: 5%", "초당 공격 횟수: 1.2"),
    )

    private val mace = item(
        name = "좁은 철퇴",
        nameEn = "Slim_Mace",
        tags = listOf("한손 철퇴"),
        summary = "물리 피해: 11-17 · 치명타 명중 확률: 5%",
        stats = listOf("치명타 명중 확률: 5%", "초당 공격 횟수: 1.55"),
    )

    private val uniqueMace = item(
        name = "서리 숨결",
        nameEn = "Frostbreath",
        cat = "unique",
        tags = listOf("무기"),
        summary = "물리 피해 (8—12)~(16—20) 추가 · 냉기 피해 (8—12)~(16—20) 추가",
        meta = "좁은 철퇴",
        stats = listOf(
            "냉기 피해 (8—12)~(16—20) 추가",
            "치명타 확률 +5%",
            "이 무기로 명중한 모든 피해가 동결 축적에 반영",
        ),
    )

    private val lightningArrow = item(
        name = "번개 화살",
        nameEn = "Lightning_Arrow",
        cat = "skill_gem",
        tags = listOf("공격", "효과 범위", "투사체", "번개"),
        summary = "활로 쏘는 번개 화살",
        meta = "레벨: (1—20) · 소모: 마나 (6—40)",
        stats = listOf("물리 피해의 80%를 번개 피해로 전환", "연쇄 불가"),
    )

    private val fireball = item(
        name = "화염구",
        nameEn = "Fireball",
        cat = "skill_gem",
        tags = listOf("주문", "효과 범위", "투사체", "화염", "반복 가능"),
        summary = "화염구를 던진다",
        meta = "레벨: (1—20) · 소모: 마나 (10—104)",
        stats = listOf("(8—224)~(12—336) 화염 피해", "폭발 반경 1.7미터"),
    )

    private val heft = item(
        name = "중량",
        nameEn = "Heft",
        cat = "support_gem",
        tags = listOf("보조", "물리"),
        meta = "물리 · 유형: 중량",
        stats = listOf("보조 대상 스킬로 주는 최대 물리 명중 피해 30% 증폭"),
    )

    private val fireFocus = item(
        name = "원소 집중",
        nameEn = "Elemental_Focus",
        cat = "support_gem",
        tags = listOf("보조"),
        meta = "유형: 원소 집중",
        stats = listOf("보조 대상 스킬로 주는 원소 피해 25% 증폭", "보조 대상 스킬로 원소 상태 이상 유발 불가"),
    )

    private val rapidAttacks = item(
        name = "신속한 공격 I",
        nameEn = "Rapid_Attacks_I",
        cat = "support_gem",
        tags = listOf("보조", "공격"),
        meta = "공격 · 유형: 신속한 공격",
        stats = listOf("보조 대상 스킬의 공격 속도 20% 증가"),
    )

    // ------------------------------------------------------------------ 무기 읽기

    @Test
    fun baseWeaponReadsDamageSpeedAndCrit() {
        val weapons = SkillLab.weapons(listOf(bow))
        assertEquals(1, weapons.size)
        val w = weapons.first()
        assertFalse(w.unique)
        assertEquals(6.0, w.damage[SkillLab.Bucket.PHYSICAL]!!.low, 0.001)
        assertEquals(9.0, w.damage[SkillLab.Bucket.PHYSICAL]!!.high, 0.001)
        assertEquals(1.2, w.aps, 0.001)
        assertEquals(5.0, w.critChance, 0.001)
        assertEquals(WeaponVisualType.BOW, w.type)
    }

    @Test
    fun shieldsAndQuiversAreNotWeapons() {
        val shield = item(name = "녹슨 방패", tags = listOf("방패"), summary = "막기 확률: 25%")
        val quiver = item(name = "불 화살통", tags = listOf("화살통"), summary = "공격 시 화염 피해 3~5 추가")
        assertTrue(SkillLab.weapons(listOf(shield, quiver)).isEmpty())
    }

    @Test
    fun uniqueWeaponKeepsBaseAndAddsItsOwnOptions() {
        val weapons = SkillLab.weapons(listOf(mace, uniqueMace))
        val unique = weapons.first { it.unique }
        // 베이스 타입(좁은 철퇴)의 물리 피해를 그대로 쓰고
        assertEquals(11.0, unique.damage[SkillLab.Bucket.PHYSICAL]!!.low, 0.001)
        assertEquals(17.0, unique.damage[SkillLab.Bucket.PHYSICAL]!!.high, 0.001)
        assertEquals(1.55, unique.aps, 0.001)
        // 냉기 피해 (8—12)~(16—20) 추가 → 굴림 중간값 10~18
        val cold = unique.added[SkillLab.Bucket.COLD]!!
        assertEquals(10.0, cold.low, 0.001)
        assertEquals(18.0, cold.high, 0.001)
        // 치명타 확률 +5% → 기본 5% + 5%
        assertEquals(10.0, unique.critChance, 0.001)
        // 옵션 줄은 하나도 빠짐없이 '적용' 또는 '제외'로 남는다
        assertEquals(uniqueMace.stats.size, unique.applied.size + unique.ignored.size)
        assertTrue(unique.ignored.any { it.contains("동결 축적") })
    }

    @Test
    fun uniqueWithoutKnownBaseIsSkipped() {
        val orphan = uniqueMace.copy(name = "이름 없는 유물", meta = "없는 베이스")
        assertTrue(SkillLab.weapons(listOf(orphan)).isEmpty())
    }

    // ------------------------------------------------------------------ 스킬 읽기

    @Test
    fun skillReadsDamageConversionAndEffectiveness() {
        val arrow = SkillLab.skill(lightningArrow)
        assertTrue(arrow.attack)
        // 공격 피해 효과가 자료에 없으면 100%
        assertEquals(100.0, arrow.effectiveness, 0.001)
        assertFalse(arrow.effectivenessKnown)
        assertEquals(80.0, arrow.conversion[SkillLab.Bucket.LIGHTNING]!!, 0.001)

        val ball = SkillLab.skill(fireball)
        assertTrue(ball.spell)
        assertEquals(1, ball.damage.size)
        val dmg = ball.damage.first()
        // 1레벨 8~12, 20레벨 224~336
        assertEquals(8.0, dmg.lowAt(1), 0.001)
        assertEquals(336.0, dmg.highAt(20), 0.001)
        assertEquals(224.0, dmg.lowAt(20), 0.001)
    }

    @Test
    fun skillLevelBeyondTwentyExtendsTheCurve() {
        val ball = SkillLab.skill(fireball)
        val dmg = ball.damage.first()
        val step = (224.0 - 8.0) / 19.0
        assertEquals(224.0 + step * 3, dmg.lowAt(23), 0.001)
    }

    // ------------------------------------------------------------------ 보조 젬 읽기

    @Test
    fun supportReadsMoreMultiplierAndScope() {
        val s = SkillLab.support(fireFocus)
        assertEquals(1, s.mods.size)
        val mod = s.mods.first()
        assertEquals(SkillLab.ModKind.MORE, mod.kind)
        assertEquals(SkillLab.Scope.ELEMENTAL, mod.scope)
        assertEquals(25.0, mod.value, 0.001)
    }

    @Test
    fun supportSpeedIsReadAsAttackSpeed() {
        val s = SkillLab.support(rapidAttacks)
        assertEquals(20.0, s.attackSpeedPct, 0.001)
        assertTrue(s.mods.isEmpty())
    }

    @Test
    fun physicalSupportIsNotAppliedToFireSpell() {
        val heftEffect = SkillLab.support(heft)
        val ball = SkillLab.skill(fireball)
        assertNotNull("물리 보조가 화염 주문에 붙었다", SkillLab.mismatch(heftEffect, ball))
        val arrow = SkillLab.skill(lightningArrow)
        assertNull("물리 보조가 물리 활 스킬에 안 붙었다: ${SkillLab.mismatch(heftEffect, arrow)}", SkillLab.mismatch(heftEffect, arrow))
    }

    // ------------------------------------------------------------------ DPS 계산

    private fun simpleWeapon(
        physLow: Double = 10.0,
        physHigh: Double = 20.0,
        aps: Double = 1.0,
        crit: Double = 5.0,
    ) = SkillLab.Weapon(
        id = "test",
        name = "시험용 철퇴",
        nameEn = "Test",
        unique = false,
        baseName = "시험용 철퇴",
        typeLabel = "한손 철퇴",
        type = WeaponVisualType.MACE,
        damage = mapOf(SkillLab.Bucket.PHYSICAL to SkillLab.Range(physLow, physHigh)),
        added = emptyMap(),
        mods = emptyList(),
        aps = aps,
        attackSpeedPct = 0.0,
        castSpeedPct = 0.0,
        critChance = crit,
        critChancePct = 0.0,
        critMultiPct = 0.0,
        spellDamagePct = 0.0,
        skillLevel = 0,
        spellSkillLevel = 0,
        icon = "",
        lines = emptyList(),
        applied = emptyList(),
        ignored = emptyList(),
    )

    private fun strikeSkill() = SkillLab.Skill(
        id = "strike",
        name = "시험 타격",
        nameEn = "Test Strike",
        icon = "",
        tags = listOf("공격", "근접", "효과 범위", "물리"),
        meta = "",
        stats = emptyList(),
        attack = true,
        spell = false,
        effectiveness = 100.0,
        effectivenessKnown = true,
        damage = emptyList(),
        conversion = emptyMap(),
        convertsFrom = emptySet(),
        critChance = 5.0,
        addedCastTime = 0.0,
        profile = SkillProfiles.ofNames("Sunder", "분쇄", listOf("공격", "근접", "효과 범위", "물리"), ""),
        notes = emptyList(),
    )

    @Test
    fun attackDpsIsWeaponDamageTimesSpeedTimesCrit() {
        val result = SkillLab.compute(simpleWeapon(), strikeSkill(), emptyList())
        // 평균 15 × 1.0회/초 × 치명타 기대 배수
        val critFactor = 1.0 + 0.05 * (150.0 / 100.0 - 1.0)
        assertEquals(15.0 * 1.0 * critFactor, result.dps, 0.001)
        assertEquals("한 대 피해 · 경고=${result.warnings}", 15.0, result.hit, 0.001)
        assertTrue("경고가 있다: ${result.warnings}", result.warnings.isEmpty())
    }

    @Test
    fun moreMultiplierRaisesDpsExactly() {
        val weapon = simpleWeapon()
        val skill = strikeSkill()
        val base = SkillLab.compute(weapon, skill, emptyList()).dps
        val withSupport = SkillLab.compute(weapon, skill, listOf(SkillLab.support(heft))).dps
        assertEquals(base * 1.3, withSupport, 0.001)
        assertEquals(30.0, SkillLab.compute(weapon, skill, listOf(SkillLab.support(heft))).deltaPct, 1e-9)
    }

    @Test
    fun attackSpeedSupportRaisesDpsByItsPercent() {
        val weapon = simpleWeapon()
        val skill = strikeSkill()
        val base = SkillLab.compute(weapon, skill, emptyList()).dps
        val faster = SkillLab.compute(weapon, skill, listOf(SkillLab.support(rapidAttacks))).dps
        assertEquals(base * 1.2, faster, 0.001)
    }

    @Test
    fun conversionMovesPhysicalIntoElementWithoutChangingTotal() {
        val weapon = simpleWeapon()
        val arrow = SkillLab.skill(lightningArrow)
        val result = SkillLab.compute(weapon, arrow, emptyList())
        // 80%가 번개로 바뀌고 물리는 20%만 남는다
        assertEquals(3.0, result.perBucket[SkillLab.Bucket.PHYSICAL]!!, 0.001)
        assertEquals(12.0, result.perBucket[SkillLab.Bucket.LIGHTNING]!!, 0.001)
    }

    @Test
    fun spellDpsComesFromGemAndCastTime() {
        val ball = SkillLab.skill(fireball)
        val result = SkillLab.compute(null, ball, emptyList())
        val hit = (224.0 + 336.0) / 2.0
        val castTime = SkillLab.baseCastTime(ball)
        val critFactor = 1.0 + 0.05 * (150.0 / 100.0 - 1.0)
        assertEquals(hit * (1.0 / castTime) * critFactor, result.dps, 0.001)
        assertTrue("주문은 무기 없이도 계산돼야 한다", result.warnings.isEmpty())
    }

    @Test
    fun attackWithoutWeaponAsksForWeapon() {
        val result = SkillLab.compute(null, strikeSkill(), emptyList())
        assertEquals(0.0, result.dps, 0.001)
        assertTrue(result.warnings.any { it.contains("무기") })
    }

    @Test
    fun physicalSupportOnFireSpellIsIgnoredWithReason() {
        val ball = SkillLab.skill(fireball)
        val base = SkillLab.compute(null, ball, emptyList()).dps
        val withHeft = SkillLab.compute(null, ball, listOf(SkillLab.support(heft)))
        assertEquals(base, withHeft.dps, 0.001)
        assertTrue(withHeft.warnings.any { it.contains("물리") })
    }

    @Test
    fun attributesAreZero() {
        assertEquals(0, SkillLab.STR)
        assertEquals(0, SkillLab.DEX)
        assertEquals(0, SkillLab.INT)
    }

    @Test
    fun minionSkillIsNotPlayerDps() {
        val minion = SkillLab.skill(
            item(
                name = "해골 전사",
                nameEn = "Skeletal_Warrior",
                cat = "skill_gem",
                tags = listOf("소환수", "지속시간"),
                summary = "해골 전사를 소환한다",
                stats = listOf("소환수 하나당 마나 30 점유"),
            )
        )
        val result = SkillLab.compute(simpleWeapon(), minion, emptyList())
        assertEquals(0.0, result.dps, 0.001)
        assertTrue(result.warnings.any { it.contains("소환수") })
    }

    // ------------------------------------------------------------------ 실제 카탈로그

    private val catalog by lazy {
        val file = File("src/main/assets/poe2db_kr.json")
        assertTrue("카탈로그가 없다: ${file.absolutePath}", file.exists())
        val root = JSONObject(file.readText())
        val items = root.optJSONArray("items")
        val out = ArrayList<CatalogItem>()
        for (i in 0 until (items?.length() ?: 0)) {
            val o = items?.optJSONObject(i) ?: continue
            fun strings(key: String): List<String> {
                val array = o.optJSONArray(key) ?: return emptyList()
                val values = ArrayList<String>(array.length())
                for (index in 0 until array.length()) {
                    val value = array.optString(index)
                    if (value.isNotEmpty()) values += value
                }
                return values
            }
            out += CatalogItem(
                name = o.optString("name"),
                nameEn = o.optString("nameEn"),
                cat = o.optString("cat"),
                catLabel = o.optString("catLabel"),
                tags = strings("tags"),
                summary = o.optString("summary"),
                meta = o.optString("meta"),
                stats = strings("stats"),
                icon = o.optString("icon"),
                url = o.optString("url"),
            )
        }
        out
    }

    @Test
    fun realCatalogWeaponsAreAllReadable() {
        val weapons = SkillLab.weapons(catalog)
        val white = weapons.filter { !it.unique }
        val uniques = weapons.filter { it.unique }
        println("[TEST] 흰색 무기=${white.size} 고유 무기=${uniques.size}")
        assertTrue("흰색 무기가 너무 적다: ${white.size}", white.size > 300)
        // 카탈로그의 고유 무기(무기 태그)가 하나도 빠지지 않아야 한다 — 부적(오프핸드)은 무기가 아니다
        val catalogUniqueWeapons = catalog.count { it.cat == "unique" && it.tags.contains("무기") }
        assertEquals(catalogUniqueWeapons, uniques.size)
        // 활·철퇴 같은 공격 무기는 피해 수치가 있어야 한다
        val withDamage = white.count { it.flatDamage > 0.0 }
        println("[TEST] 피해 수치가 있는 흰색 무기=$withDamage")
        assertTrue("피해 수치를 못 읽은 무기가 많다: $withDamage/${white.size}", withDamage > 300)
        // 공격 무기(활)는 전부 피해·공속을 읽는다
        val bows = white.filter { it.type == WeaponVisualType.BOW }
        assertTrue(bows.isNotEmpty())
        assertTrue("활의 공격 속도를 못 읽었다", bows.all { it.aps > 0.0 })
        assertTrue("활의 피해를 못 읽었다", bows.all { it.flatDamage > 0.0 })
        // 고유 무기는 모든 옵션 줄이 적용/제외 어딘가에 남는다
        uniques.forEach { w ->
            assertEquals("${w.name} 옵션 줄이 빠졌다", w.lines.size, w.applied.size + w.ignored.size)
        }
    }

    @Test
    fun realCatalogSupportsAndSkillsAreReadable() {
        val supports = SkillLab.supports(catalog)
        val skills = SkillLab.skills(catalog)
        println("[TEST] 보조 젬=${supports.size} 스킬 젬=${skills.size}")
        assertEquals(642, supports.size)
        assertEquals(492, skills.size)
        // 피해를 건드리는 보조 젬이 충분히 읽혀야 한다
        val damaging = supports.count { it.changesDamage || it.attackSpeedPct != 0.0 || it.castSpeedPct != 0.0 }
        println("[TEST] 피해·속도에 영향을 주는 보조 젬=$damaging")
        assertTrue("보조 젬 효과를 거의 못 읽었다: $damaging", damaging > 170)
        // 보조 젬의 모든 줄은 '적용' 또는 '제외' 어딘가에 남는다 (줄이 조용히 사라지지 않는다)
        supports.filter { it.stats.isNotEmpty() }.forEach { s ->
            assertEquals("${s.name} 줄이 빠졌다", s.stats.size, s.notes.size + s.ignored.size)
        }
        // 주문 스킬은 대부분 젬 피해 수치가 있다 (1.0에는 버프·소환처럼 피해가 없는 주문이 늘었다).
        val spells = skills.filter { it.spell }
        val withDamage = spells.count { it.damage.isNotEmpty() }
        println("[TEST] 피해 수치가 있는 주문 스킬=$withDamage/${spells.size}")
        assertTrue("주문 스킬 피해를 못 읽었다: $withDamage", withDamage >= 40)
        // 공격 스킬은 무기가 있어야 계산된다
        val attacks = skills.filter { it.attack && !it.spell }
        assertTrue(attacks.isNotEmpty())
        val weapon = SkillLab.weapons(catalog).first { it.type == WeaponVisualType.BOW && it.flatDamage > 0 }
        val computable = attacks.count { SkillLab.compute(weapon, it, emptyList()).dps > 0.0 }
        println("[TEST] 활을 들었을 때 DPS가 나오는 공격 스킬=$computable/${attacks.size}")
        assertTrue("공격 스킬 DPS가 거의 안 나온다: $computable", computable > attacks.size / 2)
    }

    @Test
    fun realSupportChangesRealSkillDps() {
        // 실제 자료로: 번개 화살 + 원소 집중(원소 피해 25% 증폭)이면 DPS가 25% 오른다
        val skills = SkillLab.skills(catalog)
        val supports = SkillLab.supports(catalog)
        val arrow = skills.first { it.nameEn.replace("_", " ") == "Lightning Arrow" }
        val focus = supports.first { it.nameEn.replace("_", " ") == "Elemental Focus" }
        val weapon = SkillLab.weapons(catalog)
            .filter { it.type == WeaponVisualType.BOW && it.flatDamage > 0 }
            .maxByOrNull { it.flatDamage }!!
        val base = SkillLab.compute(weapon, arrow, emptyList())
        val boosted = SkillLab.compute(weapon, arrow, listOf(focus))
        println(
            "[TEST] ${weapon.name} + ${arrow.name}: 기준 ${base.dps.toLong()} → " +
                "원소 집중 ${boosted.dps.toLong()} (${String.format("%.1f", boosted.deltaPct)}%)"
        )
        assertTrue(base.dps > 0.0)
        // 원소 집중은 원소 몫(전환된 80%)에만 25% 증폭을 건다 — 물리 몫은 그대로다
        assertTrue("원소 집중이 DPS를 안 올렸다", boosted.dps > base.dps)
        assertTrue("증가폭이 너무 크다: ${boosted.deltaPct}%", boosted.deltaPct in 15.0..26.0)
    }

    @Test
    fun uniqueWeaponBeatsWhiteBaseWithSameBaseType() {
        val items = catalog
        val white = SkillLab.weapons(items).filter { !it.unique }
        val uniques = SkillLab.weapons(items).filter { it.unique }
        val arrow = SkillLab.skills(items).first { it.nameEn.replace("_", " ") == "Lightning Arrow" }
        // 같은 베이스 타입의 흰색과 고유를 골라 DPS를 비교한다
        val pairs = uniques.mapNotNull { u ->
            white.firstOrNull { it.name == u.baseName }?.let { w -> w to u }
        }
        println("[TEST] 흰색/고유 짝=${pairs.size}")
        assertTrue(pairs.isNotEmpty())
        val (w, u) = pairs.first()
        val whiteDps = SkillLab.compute(w, arrow, emptyList()).dps
        val uniqueDps = SkillLab.compute(u, arrow, emptyList()).dps
        println("[TEST] ${w.name} ${whiteDps.toLong()} vs ${u.name}(고유) ${uniqueDps.toLong()}")
        assertTrue("고유 무기 옵션이 DPS에 하나도 안 들어갔다", uniqueDps != whiteDps)
    }
}
