package com.sunuhwi.poe2dbkr

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 스킬 랩의 무기 호환 판정 검증 — "이 무기를 들고 이 스킬을 쓸 수 있는가".
 *
 * 1) 스킬 461종 표(`skill-gems-461.tsv`)의 `사용 무기` 열과 앱 표([SkillWeaponNeeds])가 전수로 같은지 본다.
 * 2) 앱에 들어 있는 실제 카탈로그(poe2db_kr.json)의 스킬·무기로 대표 자리를 확인한다.
 *    · 주문(화염구)은 어떤 무기를 들어도 쓴다 — 무기가 없어도 쓴다.
 *    · 무기 전용 공격(도약 강타·번개 화살·폭풍의 종)은 그 무기군에서만 쓴다.
 *    · 맨손 스킬(주먹질)은 무기를 들면 막힌다.
 *    · 손 개수가 적힌 스킬(별붙이 맹공·세계 절단)은 그 손의 무기만 받는다.
 *    · 방패 스킬(흘려보내기)은 한손 무기와 함께 쓴다.
 * 3) 무기 고르기 창이 장착한 스킬을 못 쓰는 무기를 막는지, 스킬 고르기 창이 쓸 수 있는 스킬을 위에 두는지 본다.
 */
class SkillWeaponNeedTest {

    private data class Row(val no: Int, val ko: String, val en: String, val weapon: String)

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
            )
        }
    }

    // ------------------------------------------------------------------ 표 ↔ 앱 표

    /**
     * 표의 `사용 무기` 열 → 앱이 내놓아야 하는 요구 무기.
     * (`사용 무기` 열은 [SkillProfile.weapon] — 손에 드는 무기 — 와 다른 열이다. 주문은 지팡이를 들지만 무기는 안 가린다.)
     */
    private fun expected(row: Row): List<WeaponRule> {
        // poe2db 는 기본 공격을 한손·양손 변형으로 따로 둔다 → 어느 쪽 무기로도 쓴다
        when (row.en.lowercase()) {
            "mace strike" -> return listOf(WeaponRule(WeaponVisualType.MACE))
            "sword slash" -> return listOf(WeaponRule(WeaponVisualType.SWORD))
            "axe slash" -> return listOf(WeaponRule(WeaponVisualType.AXE))
        }
        val bow = WeaponRule(WeaponVisualType.BOW)
        val crossbow = WeaponRule(WeaponVisualType.CROSSBOW)
        val spear = WeaponRule(WeaponVisualType.SPEAR)
        val shield = WeaponRule(WeaponVisualType.SHIELD)
        return when (row.weapon) {
            "활" -> listOf(bow)
            "쇠뇌" -> listOf(crossbow)
            "창" -> listOf(spear)
            "육척봉" -> listOf(WeaponRule(WeaponVisualType.QUARTERSTAFF))
            "철퇴(한손·양손)" -> listOf(WeaponRule(WeaponVisualType.MACE))
            "한손 철퇴" -> listOf(WeaponRule(WeaponVisualType.MACE, Handedness.ONE))
            "양손 철퇴" -> listOf(WeaponRule(WeaponVisualType.MACE, Handedness.TWO))
            "단검" -> listOf(WeaponRule(WeaponVisualType.DAGGER))
            "쌍단검 / 단검·패링 방패" -> listOf(WeaponRule(WeaponVisualType.DAGGER), shield)
            "검(한손·양손)" -> listOf(WeaponRule(WeaponVisualType.SWORD))
            "양손 검" -> listOf(WeaponRule(WeaponVisualType.SWORD, Handedness.TWO))
            "양손 검 / 쌍검" -> listOf(WeaponRule(WeaponVisualType.SWORD))
            "한손 도끼" -> listOf(WeaponRule(WeaponVisualType.AXE, Handedness.ONE))
            "방어도 있는 방패", "방패", "버클러" -> listOf(shield)
            "클로" -> listOf(WeaponRule(WeaponVisualType.CLAW))
            "도리깨" -> listOf(WeaponRule(WeaponVisualType.FLAIL))
            "마법봉" -> listOf(WeaponRule(WeaponVisualType.WAND))
            "비무장" -> listOf(WeaponRule(WeaponVisualType.NONE))
            "활 / 창" -> listOf(bow, spear)
            "활 / 쇠뇌 / 창" -> listOf(bow, crossbow, spear)
            // 부적은 보조 아이템이라 무기를 가리지 않는다 (형태 변환은 야수 몸으로 싸운다)
            "부적" -> emptyList()
            "무기 무관", "무기 무관(주문)", "무기 무관(소환)", "무기 무관(버프형)", "무기 무관(명령)",
            "무기 무관(덫)", "무기 무관(징표)", "무기 무관(함성)", "무기 무관(깃발)", "무기 무관(형태 변환)",
            "모든 무도 무기", "모든 무도 무기·비무장", "무도 무기(부적 제외)",
            "근접 무도 무기", "근접 무도 무기·비무장", "근접 무도 무기(부적 제외)",
            -> emptyList()
            else -> error("표에 새 사용 무기 라벨이 생겼다: ${row.ko} / '${row.weapon}'")
        }
    }

    @Test
    fun everySheetRowHasItsWeaponNeed() {
        val wrong = ArrayList<String>()
        for (row in rows) {
            val want = expected(row)
            val got = SkillWeaponNeeds.of(row.en, row.ko)
            if (got.rules != want) {
                wrong += "${row.no} ${row.ko}: 표 '${row.weapon}' / 앱 '${got.label}'"
            }
        }
        println("[TEST] 표 ${rows.size}행 · 요구 무기가 다른 스킬 ${wrong.size}건")
        wrong.take(20).forEach { println("    $it") }
        assertTrue("표와 앱 표가 다르다: $wrong", wrong.isEmpty())
        // 표에 적힌 이름이 하나도 빠지지 않아야 하고, 1.0에서 새로 들어온 스킬은 표에만 더 있다.
        assertTrue("표 이름이 앱 표에 빠졌다", SkillWeaponNeeds.size >= rows.size)
        assertTrue("겹친 이름이 많다: ${SkillWeaponNeeds.declared}", SkillWeaponNeeds.declared - SkillWeaponNeeds.size <= 2)
    }

    @Test
    fun everyGemInTheAppHasItsWeaponNeed() {
        val missing = SkillProfiles.ALL.filter { !SkillWeaponNeeds.has(it.en, it.ko) }.map { it.ko }
        println("[TEST] 앱 스킬 ${SkillProfiles.ALL.size}종 · 요구 무기가 없는 스킬 ${missing.size}건 $missing")
        assertTrue("요구 무기가 없는 스킬: $missing", missing.isEmpty())
    }

    @Test
    fun weaponNeedsCoverAllSheetWeaponLabels() {
        // 표가 쓰는 사용 무기 라벨은 위 expected() 가 모두 알고 있어야 한다 (새 라벨이 생기면 테스트가 먼저 터진다)
        val labels = rows.map { it.weapon }.distinct()
        val unknown = labels.filter { label ->
            runCatching { expected(rows.first { it.weapon == label }) }.isFailure
        }
        println("[TEST] 표의 사용 무기 라벨 ${labels.size}가지 $labels")
        assertTrue("모르는 라벨: $unknown", unknown.isEmpty())
    }

    // ------------------------------------------------------------------ 실제 카탈로그

    private val catalog: List<CatalogItem> by lazy {
        val file = File("src/main/assets/poe2db_kr.json")
        assertTrue("카탈로그가 없다: ${file.absolutePath}", file.exists())
        val items = JSONObject(file.readText()).optJSONArray("items")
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

    private val weapons: List<SkillLab.Weapon> by lazy { SkillLab.weapons(catalog) }
    private val skills: List<SkillLab.Skill> by lazy { SkillLab.skills(catalog) }

    private fun skill(nameEn: String): SkillLab.Skill {
        val key = SkillWeaponNeeds.keyOf(nameEn)
        return skills.firstOrNull { SkillWeaponNeeds.keyOf(it.nameEn) == key }
            ?: error("카탈로그에 없는 스킬: $nameEn")
    }

    /** 흰색 무기 중 그 표기(활·양손 철퇴…)의 피해가 있는 것 하나 */
    private fun weapon(typeLabel: String): SkillLab.Weapon =
        weapons.firstOrNull { !it.unique && it.typeLabel == typeLabel && it.flatDamage > 0.0 }
            ?: error("카탈로그에 없는 무기: $typeLabel")

    @Test
    fun spellsWorkWithAnyWeaponAndWithNone() {
        val fireball = skill("Fireball")
        val blocked = weapons.filter { SkillLab.blockReason(fireball, it) != null }
        println("[TEST] 화염구(주문): 무기 ${weapons.size}종 중 막힌 무기 ${blocked.size}종")
        assertTrue("주문이 막힌 무기: ${blocked.map { it.name }}", blocked.isEmpty())
        assertNull("무기가 없어도 주문은 쓴다", SkillLab.blockReason(fireball, null))
    }

    @Test
    fun weaponSkillsOnlyMatchTheirOwnWeaponGroup() {
        val leap = skill("Leap Slam")
        assertNull("한손 철퇴로 도약 강타", SkillLab.blockReason(leap, weapon("한손 철퇴")))
        assertNull("양손 철퇴로 도약 강타", SkillLab.blockReason(leap, weapon("양손 철퇴")))
        assertEquals("활로 도약 강타", "철퇴 필요", SkillLab.blockReason(leap, weapon("활")))
        assertEquals("양손 검으로 도약 강타", "철퇴 필요", SkillLab.blockReason(leap, weapon("양손 검")))
        assertEquals("육척봉으로 도약 강타", "철퇴 필요", SkillLab.blockReason(leap, weapon("육척봉")))

        val arrow = skill("Lightning Arrow")
        assertNull("활로 번개 화살", SkillLab.blockReason(arrow, weapon("활")))
        assertEquals("쇠뇌로 번개 화살", "활 필요", SkillLab.blockReason(arrow, weapon("쇠뇌")))
        assertEquals("창으로 번개 화살", "활 필요", SkillLab.blockReason(arrow, weapon("창")))

        val bell = skill("Tempest Bell")
        assertNull("육척봉으로 폭풍의 종", SkillLab.blockReason(bell, weapon("육척봉")))
        assertEquals("단검으로 폭풍의 종", "육척봉 필요", SkillLab.blockReason(bell, weapon("단검")))
    }

    @Test
    fun unarmedSkillsNeedBareHands() {
        val punch = skill("Punch")
        assertEquals("활을 들고 주먹질", "맨손 필요", SkillLab.blockReason(punch, weapon("활")))
        assertEquals("철퇴를 들고 주먹질", "맨손 필요", SkillLab.blockReason(punch, weapon("한손 철퇴")))
        // 무기를 고르지 않은 상태(맨손)는 막지 않는다 — 스킬을 먼저 고르고 무기를 고를 수 있게
        assertNull(SkillLab.blockReason(punch, null))
    }

    @Test
    fun twoHandedSkillsRefuseOneHandedWeapons() {
        val starborn = skill("Starborn Onslaught")
        assertNull("양손 철퇴로 별붙이 맹공", SkillLab.blockReason(starborn, weapon("양손 철퇴")))
        assertEquals("한손 철퇴로 별붙이 맹공", "양손 철퇴 필요", SkillLab.blockReason(starborn, weapon("한손 철퇴")))

        val worldcutter = skill("Worldcutter")
        assertNull("양손 검으로 세계 절단", SkillLab.blockReason(worldcutter, weapon("양손 검")))
        assertEquals("한손 검으로 세계 절단", "양손 검 필요", SkillLab.blockReason(worldcutter, weapon("한손 검")))
    }

    @Test
    fun basicAttacksWorkWithBothHandCounts() {
        // poe2db 는 철퇴 타격·검 베기·도끼 베기를 한손·양손 변형으로 따로 둔다
        val maceStrike = skill("Mace Strike")
        assertNull(SkillLab.blockReason(maceStrike, weapon("한손 철퇴")))
        assertNull(SkillLab.blockReason(maceStrike, weapon("양손 철퇴")))

        val swordSlash = skill("Sword Slash")
        assertNull(SkillLab.blockReason(swordSlash, weapon("한손 검")))
        assertNull(SkillLab.blockReason(swordSlash, weapon("양손 검")))

        val axeSlash = skill("Axe Slash")
        assertNull(SkillLab.blockReason(axeSlash, weapon("한손 도끼")))
        assertNull(SkillLab.blockReason(axeSlash, weapon("양손 도끼")))
    }

    @Test
    fun shieldSkillsGoWithOneHandedWeapons() {
        // 방패는 보조 손이라 한손 무기와 함께 든다 — 두손 무기로는 쓸 수 없다
        val parry = skill("Parry")
        assertNull("한손 철퇴로 흘려보내기", SkillLab.blockReason(parry, weapon("한손 철퇴")))
        assertEquals("양손 철퇴로 흘려보내기", "방패 필요", SkillLab.blockReason(parry, weapon("양손 철퇴")))
        assertEquals("활로 흘려보내기", "방패 필요", SkillLab.blockReason(parry, weapon("활")))
    }

    @Test
    fun beastFormSkillsDoNotCareAboutTheWeapon() {
        // 부적(형태 변환)은 무기를 가리지 않는다
        val slam = skill("Furious Slam")
        assertNull(SkillLab.blockReason(slam, weapon("활")))
        assertNull(SkillLab.blockReason(slam, weapon("한손 철퇴")))
    }

    @Test
    fun weaponPickerBlocksWeaponsThatCannotUseEquippedSkills() {
        val mace = weapon("한손 철퇴")
        val arrow = skill("Lightning Arrow")
        assertEquals("장착한 번개 화살을 못 쓰는 무기", listOf(arrow.name), SkillLab.blockedSkillNames(mace, listOf(arrow)))
        assertTrue("활은 번개 화살을 쓴다", SkillLab.blockedSkillNames(weapon("활"), listOf(arrow)).isEmpty())
        // 무기를 가리지 않는 스킬(화염구)만 껴 있으면 모든 무기가 열린다
        val fireball = skill("Fireball")
        val blocked = weapons.filter { SkillLab.blockedSkillNames(it, listOf(fireball)).isNotEmpty() }
        assertTrue("화염구만 있을 때 막힌 무기: ${blocked.map { it.name }}", blocked.isEmpty())
        // 스킬이 하나도 없으면 모든 무기를 고를 수 있다
        assertTrue(weapons.none { SkillLab.blockedSkillNames(it, emptyList()).isNotEmpty() })
    }

    @Test
    fun usableSkillsComeFirstInThePickerList() {
        val bow = weapon("활")
        val ordered = SkillLab.sortedForWeapon(skills, bow)
        val firstBlocked = ordered.indexOfFirst { SkillLab.blockReason(it, bow) != null }
        assertTrue("활을 들면 막히는 스킬이 있어야 한다", firstBlocked > 0)
        val blockedAfter = ordered.drop(firstBlocked).filter { SkillLab.blockReason(it, bow) != null }
        assertEquals("막힌 스킬이 뒤쪽에 모여야 한다", ordered.size - firstBlocked, blockedAfter.size)
        // 쓸 수 있는 묶음 안에서는 원래 차례를 지킨다
        val usable = ordered.take(firstBlocked).map { it.id }
        val original = skills.filter { SkillLab.blockReason(it, bow) == null }.map { it.id }
        assertEquals(usable, original)
        // 대표 확인: 활 스킬은 위쪽, 철퇴 스킬은 아래쪽
        val arrowAt = ordered.indexOfFirst { it.nameEn == "Lightning_Arrow" || SkillWeaponNeeds.keyOf(it.nameEn) == "lightning arrow" }
        val slamAt = ordered.indexOfFirst { SkillWeaponNeeds.keyOf(it.nameEn) == "leap slam" }
        assertTrue("활 스킬($arrowAt)이 철퇴 스킬($slamAt)보다 위에 있어야 한다", arrowAt in 0 until slamAt)
    }

    @Test
    fun everyWeaponHasSomeUsableSkill() {
        // 어떤 무기를 골라도 쓸 수 있는 스킬이 남아 있어야 한다 (무기 무관 스킬 295종)
        val empty = weapons.filter { w -> skills.none { SkillLab.blockReason(it, w) == null } }
        println("[TEST] 무기 ${weapons.size}종 · 쓸 수 있는 스킬이 하나도 없는 무기 ${empty.size}종")
        assertTrue("쓸 수 있는 스킬이 없는 무기: ${empty.map { it.name }}", empty.isEmpty())
        // 활을 들면 활 스킬 20종이 살아 있다
        val bow = weapon("활")
        val usable = skills.count { SkillLab.blockReason(it, bow) == null }
        println("[TEST] 활을 들었을 때 쓸 수 있는 스킬 $usable/${skills.size}")
        assertTrue("활로 쓸 수 있는 스킬이 너무 적다: $usable", usable > 300)
    }

    @Test
    fun reasonLabelsReadLikeTheWeaponList() {
        // 사유는 무기 목록에 보이는 이름 그대로여야 찾기 쉽다
        assertEquals("활", SkillWeaponNeeds.of("Lightning Arrow").label)
        assertEquals("양손 철퇴", SkillWeaponNeeds.of("Starborn Onslaught").label)
        assertEquals("철퇴", SkillWeaponNeeds.of("Leap Slam").label)
        assertEquals("맨손", SkillWeaponNeeds.of("Punch").label)
        assertEquals("방패", SkillWeaponNeeds.of("Parry").label)
        assertEquals("마법봉", SkillWeaponNeeds.of("The Stars Answer").label)
        assertEquals("활·창", SkillWeaponNeeds.of("Barrage").label)
        assertEquals("무기 무관", SkillWeaponNeeds.of("Fireball").label)
        assertNotNull(SkillWeaponNeeds.of("Lightning Arrow").rules.firstOrNull())
    }
}
