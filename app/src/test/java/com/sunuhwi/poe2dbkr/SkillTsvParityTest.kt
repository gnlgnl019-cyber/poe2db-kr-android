package com.sunuhwi.poe2dbkr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 스킬 461종 표(선우휘님 첨부 `skill-gems-461.tsv`)와 앱 표의 전수 대조.
 *
 * 표의 한 줄마다
 *  - 사용 무기  → 손에 드는 무기([WeaponVisualType])
 *  - 스킬 사용 모션 → 그 스킬만의 동작([SkillMotion])
 *  - 속성 → 피해 속성([SkillElement])
 *  - 효과 → 거는 상태([SkillEffectSpec])
 * 가 앱 표(`SkillProfiles`)와 효과 표(`SkillGemEffects`)에 그대로 들어갔는지 확인한다.
 * 그리고 대표 스킬을 실제 전투에 돌려, 적이 정말 고정·방어구 파괴·중독·출혈에 걸리는지 본다.
 */
class SkillTsvParityTest {

    private data class Row(
        val no: Int,
        val ko: String,
        val en: String,
        val weapon: String,
        val type: String,
        val element: String,
        val motion: String,
        val effect: String,
    )

    private val rows: List<Row> by lazy {
        val file = File("src/test/resources/skill-gems-461.tsv")
        assertTrue("표 파일이 없다: ${file.absolutePath}", file.exists())
        file.readLines().drop(1).mapNotNull { line ->
            val p = line.split('\t')
            if (p.size < 7 || p[0].isBlank()) return@mapNotNull null
            val name = p[1]
            val open = name.lastIndexOf('(')
            val close = name.lastIndexOf(')')
            Row(
                no = p[0].trim().toInt(),
                ko = if (open >= 0 && close > open) name.substring(0, open).trim() else name.trim(),
                en = if (open >= 0 && close > open) name.substring(open + 1, close).trim() else "",
                weapon = p[2].trim(),
                type = p[3].trim(),
                element = p[4].trim(),
                motion = p[5].trim(),
                effect = p[6].trim(),
            )
        }
    }

    private fun item(row: Row) = CatalogItem(
        name = row.ko,
        nameEn = row.en,
        cat = "skill_gem",
        catLabel = "스킬 젬",
        tags = row.type.split(",").map { it.trim() },
        summary = row.effect,
        meta = "",
        stats = emptyList(),
        icon = "",
        url = "https://poe2db.tw/kr/${row.en.replace(' ', '_')}",
    )

    private fun world(row: Row, seed: Long = 9L): BattleWorld {
        val w = SkillPreview.world(item(row), seed)
        // 미리보기 허수아비 바로 옆에서 시작해 첫 시전이 반드시 적중하게 한다.
        val dummy = w.enemies.first()
        w.player.x = (dummy.x - 60f).coerceIn(40f, BattleWorld.W - 40f)
        w.player.y = dummy.y
        return w
    }

    private fun tick(w: BattleWorld, seconds: Double) {
        repeat((seconds * 60).toInt()) { w.update(1.0 / 60.0) }
    }

    // ---------------------------------------------------------------- 표 ↔ 앱

    private val elementOf = mapOf(
        "물리" to SkillElement.PHYSICAL,
        "화염" to SkillElement.FIRE,
        "냉기" to SkillElement.COLD,
        "번개" to SkillElement.LIGHTNING,
        "카오스" to SkillElement.CHAOS,
    )

    /** 사용 모션 열 → 그 스킬이 써야 하는 동작 */
    private fun expectedMotions(row: Row): Set<SkillMotion> {
        val label = row.motion.substringBefore("—").trim()
        if (label == "기본 공격") {
            // 표가 '기본 공격'이라 적은 스킬 중 설명에 전용 동작이 있는 것만 따로 본다.
            return when (row.en.lowercase()) {
                "snipe" -> setOf(SkillMotion.SNIPE)
                "detonating arrow" -> setOf(SkillMotion.DETONATING_ARROW)
                "armour breaker" -> setOf(SkillMotion.ARMOUR_BREAK)
                "perfect strike" -> setOf(SkillMotion.PERFECT_STRIKE)
                "armour piercing rounds", "high velocity rounds", "glacial bolt", "crossbow shot" ->
                    setOf(SkillMotion.CROSSBOW_SHOT)
                else -> setOf(SkillMotion.DEFAULT)
            }
        }
        // 표 라벨은 '지대 마법'·'낙하 폭격'이지만 그 스킬만의 동작을 쓰는 자리
        when (row.en.lowercase()) {
            "flame wall" -> return setOf(SkillMotion.FLAME_WALL)
            "comet" -> return setOf(SkillMotion.COMET)
        }
        return setOf(
            MOTION_BY_LABEL[label]
                ?: error("표에 새 모션 라벨이 생겼다: ${row.ko} / $label"),
        )
    }

    /** 사용 무기 열 → 손에 들어야 하는 무기 (여러 개면 그중 하나) */
    private fun expectedWeapons(row: Row): Set<WeaponVisualType> {
        // 형태 변환(곰·늑대인간·와이번)은 야수 몸으로 싸운다 — 무기를 들지 않는다.
        if ("형태 변환" in row.type) return setOf(WeaponVisualType.NONE)
        return when (row.weapon) {
            "활" -> setOf(WeaponVisualType.BOW)
            "활 / 창", "활 / 쇠뇌 / 창" -> setOf(WeaponVisualType.BOW, WeaponVisualType.SPEAR, WeaponVisualType.CROSSBOW)
            "쇠뇌" -> setOf(WeaponVisualType.CROSSBOW)
            "창" -> setOf(WeaponVisualType.SPEAR)
            "육척봉" -> setOf(WeaponVisualType.QUARTERSTAFF)
            "철퇴(한손·양손)", "양손 철퇴", "한손 철퇴" -> setOf(WeaponVisualType.MACE)
            "단검", "쌍단검 / 단검·패링 방패" -> setOf(WeaponVisualType.DAGGER, WeaponVisualType.SHIELD)
            "검(한손·양손)", "양손 검", "양손 검 / 쌍검" -> setOf(WeaponVisualType.SWORD)
            "한손 도끼" -> setOf(WeaponVisualType.AXE)
            "방어도 있는 방패", "방패", "버클러" -> setOf(WeaponVisualType.SHIELD)
            "비무장" -> setOf(WeaponVisualType.NONE)
            "클로" -> setOf(WeaponVisualType.CLAW)
            "도리깨" -> setOf(WeaponVisualType.FLAIL)
            "마법봉" -> setOf(WeaponVisualType.WAND)
            "부적" -> setOf(WeaponVisualType.NONE)
            "무기 무관(주문)", "무기 무관(소환)" -> setOf(WeaponVisualType.STAFF)
            "무기 무관(버프형)", "무기 무관(명령)", "무기 무관(덫)", "무기 무관(징표)",
            "무기 무관(함성)", "무기 무관(깃발)", "무기 무관(형태 변환)", "무기 무관",
            -> setOf(WeaponVisualType.NONE)
            // 무기를 가리지 않는 스킬은 동작에 맞는 무기를 골라도 된다.
            "모든 무도 무기", "모든 무도 무기·비무장", "무도 무기(부적 제외)",
            "근접 무도 무기", "근접 무도 무기·비무장", "근접 무도 무기(부적 제외)",
            -> WeaponVisualType.values().toSet()
            else -> error("표에 새 무기 라벨이 생겼다: ${row.ko} / ${row.weapon}")
        }
    }

    @Test
    fun theSheetHas461Rows() {
        assertEquals("461종 표의 줄 수", 461, rows.size)
        assertEquals("번호가 1부터 461까지", (1..461).toList(), rows.map { it.no })
        assertEquals("스킬 이름이 겹친다", rows.size, rows.map { it.ko }.distinct().size)
        println("[TEST] 표 ${rows.size}행 · 영문 이름 ${rows.count { it.en.isNotBlank() }}개")
    }

    @Test
    fun everyRowHasItsProfileWeaponAndMotion() {
        val wrongWeapon = ArrayList<String>()
        val wrongMotion = ArrayList<String>()
        val wrongElement = ArrayList<String>()
        val missing = ArrayList<String>()

        for (row in rows) {
            val profile = SkillProfiles.tableLookup(row.en, row.ko)
            if (profile == null) {
                missing.add(row.ko)
                continue
            }
            val weapons = expectedWeapons(row)
            if (profile.weapon !in weapons) {
                wrongWeapon.add("${row.ko}: 표 ${row.weapon} / 앱 ${profile.weapon.label}")
            }
            val motions = expectedMotions(row)
            if (profile.motion !in motions) {
                wrongMotion.add("${row.ko}: 표 ${row.motion.substringBefore("—").trim()} / 앱 ${profile.motion.label}")
            }
            val element = elementOf[row.element]
            if (element != null && profile.element != element) {
                wrongElement.add("${row.ko}: 표 ${row.element} / 앱 ${profile.element.label}")
            }
        }

        println("[TEST] 표에 없는 스킬 ${missing.size}건 $missing")
        println("[TEST] 무기가 표와 다른 스킬 ${wrongWeapon.size}건")
        wrongWeapon.forEach { println("    $it") }
        println("[TEST] 모션이 표와 다른 스킬 ${wrongMotion.size}건")
        wrongMotion.forEach { println("    $it") }
        println("[TEST] 속성이 표와 다른 스킬 ${wrongElement.size}건 $wrongElement")

        assertTrue("표에 없는 스킬: $missing", missing.isEmpty())
        assertTrue("무기가 표와 다른 스킬: $wrongWeapon", wrongWeapon.isEmpty())
        assertTrue("모션이 표와 다른 스킬: $wrongMotion", wrongMotion.isEmpty())
        assertTrue("속성이 표와 다른 스킬: $wrongElement", wrongElement.isEmpty())
    }

    @Test
    fun onlyTrueBasicAttacksStayDefault() {
        val defaults = SkillProfiles.ALL.filter { it.motion == SkillMotion.DEFAULT }.map { it.ko }
        println("[TEST] 기본 공격으로 남은 스킬 $defaults")
        assertEquals(
            "기본 공격은 무기를 든 맨몸 타격 세 개뿐이어야 한다",
            listOf("검 베기", "철퇴 타격", "활 사격").sorted(),
            defaults.sorted(),
        )
        // 브리프가 짚은 네 스킬은 각자 전용 동작을 가진다.
        assertEquals(SkillMotion.SNIPE, SkillProfiles.tableLookup("Snipe")!!.motion)
        assertEquals(SkillMotion.DETONATING_ARROW, SkillProfiles.tableLookup("Detonating Arrow")!!.motion)
        assertEquals(SkillMotion.ARMOUR_BREAK, SkillProfiles.tableLookup("Armour Breaker")!!.motion)
        assertEquals(SkillMotion.PERFECT_STRIKE, SkillProfiles.tableLookup("Perfect Strike")!!.motion)
    }

    @Test
    fun everyMotionHasItsOwnPose() {
        // 표가 쓰는 모든 모션은 그 형태의 기본 자세와 다른 스틱맨 동작을 가져야 한다
        // (없으면 "기본 공격"과 같은 자세로 뭉개진다).
        val all = SkillProfiles.ALL
        val motions = all.map { it.motion }.distinct()
        val bare = ArrayList<String>()
        // 몸은 형태 기본 자세를 그대로 쓰고 이펙트(폭발·투사체·광선·문양)로만 갈리는 모션들.
        val effectOnly = setOf(
            SkillMotion.CHAOS_SPREAD, SkillMotion.CHAOS_BOLT, SkillMotion.PHYSICAL_BOLT,
            SkillMotion.LIGHTNING_BOLT, SkillMotion.ELEMENT_NOVA, SkillMotion.ELEMENT_BURST,
            SkillMotion.SELF_BUFF, SkillMotion.GROUND_RUNE, SkillMotion.MARK,
            SkillMotion.POISON_CLOUD, SkillMotion.FROST_BOMB, SkillMotion.ICE_NOVA,
            SkillMotion.SPELL_ORB, SkillMotion.SPIRIT_GUST, SkillMotion.LIGHTNING_STRIKE,
        )
        for (motion in motions) {
            if (motion == SkillMotion.DEFAULT || motion in effectOnly) continue
            val profile = all.first { it.motion == motion }
            val form = SkillPreview.formOf(profile)
            val own = SkillPoses.pose(motion, form, attack = 0.5f, walk = 0f, moving = false, time = 0f)
            val base = SkillPoses.pose(SkillMotion.DEFAULT, form, attack = 0.5f, walk = 0f, moving = false, time = 0f)
            val differs = listOf(
                own.shoulderFront - base.shoulderFront,
                own.shoulderBack - base.shoulderBack,
                own.crouch - base.crouch,
                own.weapon - base.weapon,
                own.rise - base.rise,
                own.lean - base.lean,
            ).any { kotlin.math.abs(it) > 0.05f }
            if (!differs) bare.add("${motion.label}(${profile.ko})")
        }
        println("[TEST] 모션 ${motions.size}종 · 기본 자세와 같은 모션 $bare")
        assertTrue("동작이 기본 자세와 같은 모션: $bare", bare.isEmpty())
        // 표의 전용 동작 일곱 가지는 각자 자세를 가진다.
        val newMotions = listOf(
            SkillMotion.SNIPE, SkillMotion.DETONATING_ARROW, SkillMotion.ARMOUR_BREAK,
            SkillMotion.PERFECT_STRIKE, SkillMotion.CROSSBOW_SHOT, SkillMotion.SKY_BOMBARD,
            SkillMotion.GROUND_ZONE,
        )
        for (motion in newMotions) {
            val profile = all.first { it.motion == motion }
            val form = SkillPreview.formOf(profile)
            val own = SkillPoses.pose(motion, form, attack = 0.5f, walk = 0f, moving = false, time = 0f)
            val base = SkillPoses.pose(SkillMotion.DEFAULT, form, attack = 0.5f, walk = 0f, moving = false, time = 0f)
            val gap = kotlin.math.abs(own.shoulderFront - base.shoulderFront) +
                kotlin.math.abs(own.crouch - base.crouch) + kotlin.math.abs(own.weapon - base.weapon)
            assertTrue("${motion.label} 의 자세가 기본 자세와 같다", gap > 0.05f)
        }
    }

    @Test
    fun declaredEffectsAreInTheEffectTable() {
        val checks = listOf(
            "중독" to { s: SkillEffectSpec -> s.poison },
            "출혈" to { s: SkillEffectSpec -> s.bleed },
            "감전" to { s: SkillEffectSpec -> s.shock },
            "동결" to { s: SkillEffectSpec -> s.freeze },
            "점화" to { s: SkillEffectSpec -> s.ignite },
            "고정" to { s: SkillEffectSpec -> s.pin },
            "밀어내" to { s: SkillEffectSpec -> s.knockback },
            "마무리 타격" to { s: SkillEffectSpec -> s.cull },
        )
        val missed = ArrayList<String>()
        for (row in rows) {
            val spec = SkillGemEffects.of(row.ko)
            for ((word, has) in checks) {
                if (row.effect.contains(word) && !has(spec)) missed.add("${row.ko}: $word")
            }
            if (row.effect.contains("방어구") && row.effect.contains("파괴") && !spec.armourBreak) {
                missed.add("${row.ko}: 방어구 파괴")
            }
        }
        println("[TEST] 효과 표 ${SkillGemEffects.size}건 · 빠진 효과 ${missed.size}건")
        missed.take(20).forEach { println("    $it") }
        assertTrue("효과 열이 말한 상태가 효과 표에 없다: $missed", missed.isEmpty())
    }

    // ---------------------------------------------------------------- 전투에서 실제로

    private fun row(nameEn: String): Row = rows.first { it.en.equals(nameEn, ignoreCase = true) }

    @Test
    fun everySkillRunsInThePreview() {
        val failures = ArrayList<String>()
        var damaged = 0
        for (row in rows) {
            try {
                val w = world(row)
                val before = w.damageDealt
                tick(w, 2.0)
                if (w.damageDealt > before) damaged++
            } catch (t: Throwable) {
                failures.add("${row.no} ${row.ko}: ${t.javaClass.simpleName} ${t.message}")
            }
        }
        println("[TEST] 미리보기 461종 · 피해를 준 스킬 $damaged · 실패 ${failures.size}")
        failures.take(10).forEach { println("    $it") }
        assertTrue("미리보기에서 터진 스킬: $failures", failures.isEmpty())
        assertTrue("피해를 주는 스킬이 너무 적다: $damaged", damaged > 250)
    }

    /** 몇 초 동안 돌리며 그 상태가 한 번이라도 걸렸는지 본다 (걸렸다가 풀리는 것이 정상이다) */
    private fun sawStatus(w: BattleWorld, seconds: Double, check: (Enemy) -> Boolean): Boolean {
        val dummy = w.enemies.first()
        var seen = false
        repeat((seconds * 60).toInt()) {
            w.update(1.0 / 60.0)
            if (check(dummy)) seen = true
        }
        return seen
    }

    @Test
    fun armourBreakAndPinAreAppliedInBattle() {
        // 방어구 파괴자 — 철퇴로 밀어내며 방어구를 부순다
        val breaker = world(row("Armour Breaker"))
        val broke = sawStatus(breaker, 3.0) { it.armourBreakT > 0f }
        println("[TEST] 방어구 파괴자: 방어구 파괴=$broke 피해=${breaker.damageDealt.toLong()}")
        assertTrue("방어구가 부서지지 않았다", broke)
        assertTrue("방어구 파괴자가 피해를 주지 않았다", breaker.damageDealt > 0.0)

        // 뼈 창살 — 가시가 적을 꿰뚫어 고정한다
        val cage = world(row("Bone Cage"))
        val pinned = sawStatus(cage, 3.0) { it.pinT > 0f }
        println("[TEST] 뼈 창살: 고정=$pinned 피해=${cage.damageDealt.toLong()}")
        assertTrue("적이 고정되지 않았다", pinned)
    }

    @Test
    fun poisonBleedAndCullAreAppliedInBattle() {
        val gas = world(row("Gas Arrow"))
        val poisoned = sawStatus(gas, 3.0) { it.poisonT > 0f && it.poisonDps > 0.0 }
        println("[TEST] 가스 화살: 중독=$poisoned")
        assertTrue("중독이 걸리지 않았다", poisoned)

        val guillotine = world(row("Guillotine"))
        val bleeding = sawStatus(guillotine, 4.0) { it.bleedT > 0f && it.bleedDps > 0.0 }
        println("[TEST] 단두대: 출혈=$bleeding")
        assertTrue("출혈이 걸리지 않았다", bleeding)
    }

    @Test
    fun chargedAndFallingMotionsTakeTheirOwnShape() {
        // 집중 사격(저격)과 낙하 폭격(화염 폭풍)이 각자 동작으로 나가고 피해를 준다.
        val snipe = world(row("Snipe"))
        assertEquals(SkillMotion.SNIPE, snipe.stats.motion)
        tick(snipe, 2.5)
        assertTrue("저격이 피해를 주지 않았다", snipe.damageDealt > 0.0)

        val storm = world(row("Firestorm"))
        assertEquals(SkillMotion.SKY_BOMBARD, storm.stats.motion)
        tick(storm, 4.0)
        println("[TEST] 화염 폭풍: 낙하 폭격 피해=${storm.damageDealt.toLong()}")
        assertTrue("화염 폭풍이 피해를 주지 않았다", storm.damageDealt > 0.0)
    }

    /** 몇 초 동안 그려진 이펙트 종류를 모은다 */
    private fun fxKinds(w: BattleWorld, seconds: Double): Set<FxKind> {
        val seen = HashSet<FxKind>()
        repeat((seconds * 60).toInt()) {
            w.update(1.0 / 60.0)
            for (fx in w.effects) seen.add(fx.kind)
        }
        return seen
    }

    @Test
    fun newMotionsDrawTheirOwnEffects() {
        val cases = mapOf(
            "Snipe" to setOf(FxKind.STREAK, FxKind.RING),
            "Detonating Arrow" to setOf(FxKind.SIGIL),
            "Armour Breaker" to setOf(FxKind.SHOCKWAVE, FxKind.IMPACT),
            "Perfect Strike" to setOf(FxKind.GROUND_CRACK),
            "Crossbow Shot" to setOf(FxKind.SMOKE),
            "Firestorm" to setOf(FxKind.METEOR),
            "Volcano" to setOf(FxKind.SIGIL),
        )
        for ((name, want) in cases) {
            val w = world(row(name))
            val seen = fxKinds(w, 3.0)
            println("[TEST] $name 이펙트: ${seen.joinToString { it.name }}")
            for (kind in want) {
                assertTrue("$name 이 ${kind.name} 이펙트를 그리지 않았다 (본 것: $seen)", kind in seen)
            }
        }
    }

    @Test
    fun shapeshiftSkillsFightAsTheirBeast() {
        val cases = mapOf(
            "Furious Slam" to BeastForm.BEAR,
            "Lunar Assault" to BeastForm.WEREWOLF,
            "Flame Breath" to BeastForm.WYVERN,
        )
        for ((name, beast) in cases) {
            val w = world(row(name))
            assertEquals(name, beast, w.stats.beast)
            tick(w, 2.0)
            assertTrue("$name 이 피해를 주지 않았다", w.damageDealt > 0.0)
            println("[TEST] $name → ${w.stats.beast.label} 피해=${w.damageDealt.toLong()}")
        }
    }

    @Test
    fun weaponPickedForTheSkillMatchesTheSheet() {
        // 예전에 검을 들던 활·창·육척봉 스킬이 제 무기를 드는지 한 번 더 확인한다.
        val cases = mapOf(
            "Snipe" to WeaponVisualType.BOW,
            "Detonating Arrow" to WeaponVisualType.BOW,
            "Armour Breaker" to WeaponVisualType.MACE,
            "Perfect Strike" to WeaponVisualType.MACE,
            "Whirling Slash" to WeaponVisualType.SPEAR,
            "Flicker Strike" to WeaponVisualType.QUARTERSTAFF,
            "Tempest Bell" to WeaponVisualType.QUARTERSTAFF,
            "Shield Charge" to WeaponVisualType.SHIELD,
            "Crossbow Shot" to WeaponVisualType.CROSSBOW,
            "Fireball" to WeaponVisualType.STAFF,
        )
        for ((name, weapon) in cases) {
            val profile = SkillProfiles.tableLookup(name)
            assertNotNull(name, profile)
            assertEquals(name, weapon, profile!!.weapon)
            val stats = SkillPreview.statsOf(item(row(name)))
            println("[TEST] $name → ${profile.weapon.label} / ${stats.form} / ${stats.motion.label}")
            assertEquals("$name 무기", weapon, stats.weapon)
        }
    }

    private companion object {
        /** 표의 사용 모션 라벨 → 동작 */
        val MOTION_BY_LABEL = mapOf(
            "버프" to SkillMotion.SELF_BUFF,
            "오라" to SkillMotion.AURA_PULSE,
            "소환" to SkillMotion.SUMMON,
            "명령" to SkillMotion.COMMAND,
            "연속 찌르기" to SkillMotion.STAB,
            "살상 장법" to SkillMotion.KILLING_PALM,
            "저주" to SkillMotion.CURSE,
            "폭발" to SkillMotion.ELEMENT_BURST,
            "도약 강타" to SkillMotion.LEAP_SLAM,
            "낙하 폭격" to SkillMotion.SKY_BOMBARD,
            "폭발 유탄" to SkillMotion.GRENADE,
            "쇠뇌 연사" to SkillMotion.CROSSBOW_VOLLEY,
            "덫" to SkillMotion.TRAP,
            "폭발 파동" to SkillMotion.ELEMENT_NOVA,
            "지면 룬" to SkillMotion.GROUND_RUNE,
            "지대 마법" to SkillMotion.GROUND_ZONE,
            "창 던지기" to SkillMotion.SPEAR_THROW,
            "주문 토템" to SkillMotion.TOTEM,
            "방패 돌진" to SkillMotion.SHIELD_CHARGE,
            "깃발" to SkillMotion.BANNER,
            "바람 칼날" to SkillMotion.WIND_BLADE,
            "낙뢰" to SkillMotion.LIGHTNING_STRIKE,
            "내려찍기" to SkillMotion.SLAM,
            "함성" to SkillMotion.WAR_CRY,
            "화염구" to SkillMotion.FIREBALL,
            "대지 균열" to SkillMotion.FISSURE,
            "화살비" to SkillMotion.ARROW_RAIN,
            "회오리바람" to SkillMotion.CYCLONE,
            "얼음 폭발" to SkillMotion.ICE_NOVA,
            "집중 광선" to SkillMotion.CHANNEL_BEAM,
            "야수 강타" to SkillMotion.BEAST_MAUL,
            "카오스 투사체" to SkillMotion.CHAOS_BOLT,
            "맹독 사격" to SkillMotion.POISON_SHOT,
            "징표" to SkillMotion.MARK,
            "보주" to SkillMotion.SPELL_ORB,
            "휩쓸기" to SkillMotion.CLEAVE,
            "와이번 숨결" to SkillMotion.WYVERN_BREATH,
            "서리 화살" to SkillMotion.FROST_BOLT,
            "그림자 질주" to SkillMotion.SHADOW_DASH,
            "창 찌르기" to SkillMotion.SPEAR_THRUST,
            "육척봉 회전" to SkillMotion.STAFF_SPIN,
            "영체 단검" to SkillMotion.ETHEREAL_KNIVES,
            "얼음 화살" to SkillMotion.ICE_SHOT,
            "번개 화살" to SkillMotion.LIGHTNING_ARROW,
            "연발 사격" to SkillMotion.BARRAGE,
            "연쇄 번개" to SkillMotion.CHAIN_BOLT,
            "독구름" to SkillMotion.POISON_CLOUD,
            "서리 폭탄" to SkillMotion.FROST_BOMB,
            "돌개바람" to SkillMotion.TWISTER,
            "연타" to SkillMotion.PUNCH,
            "전염" to SkillMotion.CHAOS_SPREAD,
            "물리 투사체" to SkillMotion.PHYSICAL_BOLT,
            "사술 폭발" to SkillMotion.HEX_BURST,
            "회오리 사격" to SkillMotion.TORNADO_SHOT,
            "전기불꽃" to SkillMotion.SPARK,
            "소용돌이 베기" to SkillMotion.WHIRLING_SLASH,
            "기름 유탄" to SkillMotion.OIL_GRENADE,
            "폭풍의 종" to SkillMotion.TEMPEST_BELL,
            "선회 공격" to SkillMotion.WHIRLING_ASSAULT,
            "점멸 타격" to SkillMotion.FLICKER,
            "야수 포효" to SkillMotion.BEAST_HOWL,
            "기름 포화" to SkillMotion.OIL_BARRAGE,
            "도리깨 휘두르기" to SkillMotion.FLAIL_SWING,
            "켈라리의 기만" to SkillMotion.SPIRIT_GUST,
            "어둠" to SkillMotion.DARKNESS,
            "칼날 소용돌이" to SkillMotion.BLADE_VORTEX,
        )
    }
}
