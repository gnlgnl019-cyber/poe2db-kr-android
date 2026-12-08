package com.sunuhwi.poe2dbkr

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 스킬 젬 전수 분류 검증.
 *
 * 카탈로그의 액티브 스킬 젬 461개가 모두 표에서 정확한 속성·형태·무기·소환수로
 * 매핑되는지, 그리고 예전처럼 이름만 보고 번개로 떨어지거나 저주가 사술 폭발로
 * 빠지지 않는지 확인한다. 결과는 `build/reports/skill-profiles.tsv`로 남긴다.
 */
class SkillProfileAuditTest {

    private val lightningKeys = listOf("번개", "전기", "번개", "lightning", "spark", "arc", "thunder", "storm",
        "shock", "volt", "electro", "charged", "conduct", "plasma", "뇌전", "감전", "폭풍")

    private fun items(): List<CatalogItem> {
        val root = JSONObject(File("src/main/assets/poe2db_kr.json").readText())
        val array = root.optJSONArray("items") ?: return emptyList()
        val out = ArrayList<CatalogItem>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            if (obj.optString("cat") != "skill_gem") continue
            val tags = ArrayList<String>()
            val tagsArray = obj.optJSONArray("tags")
            if (tagsArray != null) {
                for (t in 0 until tagsArray.length()) tags.add(tagsArray.optString(t))
            }
            val stats = ArrayList<String>()
            val statsArray = obj.optJSONArray("stats")
            if (statsArray != null) {
                for (t in 0 until statsArray.length()) stats.add(statsArray.optString(t))
            }
            out.add(
                CatalogItem(
                    name = obj.optString("name"),
                    nameEn = obj.optString("nameEn"),
                    cat = "skill_gem",
                    catLabel = "스킬 젬",
                    tags = tags,
                    summary = obj.optString("summary"),
                    meta = obj.optString("meta"),
                    stats = stats,
                    icon = "",
                    url = obj.optString("url"),
                )
            )
        }
        return out
    }

    @Test
    fun everySkillGemHasAnExactProfile() {
        val all = items()
        assertEquals("카탈로그 스킬 젬 수가 달라졌다", 461, all.size)

        val rows = StringBuilder("스킬\t영문\t태그\t속성\t형태\t모션\t무기\t소환수\n")
        val byForm = LinkedHashMap<SkillForm, Int>()
        val byElement = LinkedHashMap<SkillElement, Int>()
        val byMotion = LinkedHashMap<SkillMotion, Int>()
        val unknown = ArrayList<String>()
        val lightningWithoutTag = ArrayList<String>()
        val genericMelee = ArrayList<String>()

        for (item in all) {
            assertTrue("표에 없는 스킬: ${item.name} / ${item.nameEn}", SkillProfiles.isTableKnown(item.nameEn, item.name))
            val profile = SkillProfiles.of(item)
            val motion = profile.motion
            byForm[profile.form] = (byForm[profile.form] ?: 0) + 1
            byElement[profile.element] = (byElement[profile.element] ?: 0) + 1
            byMotion[motion] = (byMotion[motion] ?: 0) + 1
            rows.append(
                listOf(
                    item.name, item.nameEn, item.tags.joinToString(","), profile.element.label,
                    profile.form.label, motion.label, profile.weapon.label,
                    profile.minionKey ?: "-",
                ).joinToString("\t")
            ).append('\n')

            // 번개 태그·이름이 없는데 번개가 되는 스킬은 없어야 한다.
            if (profile.element == SkillElement.LIGHTNING) {
                val text = (item.name + " " + item.nameEn + " " + item.summary).lowercase()
                val tagged = item.tags.contains("번개")
                if (!tagged && lightningKeys.none { text.contains(it) }) lightningWithoutTag.add(item.name + "/" + item.nameEn)
            }
            // 기본 공격(DEFAULT)은 무기를 든 근접·활·쇠뇌에만 남는다.
            if (motion == SkillMotion.DEFAULT) {
                val ok = profile.form == SkillForm.STRIKE || profile.form == SkillForm.BOW ||
                    profile.form == SkillForm.CROSSBOW
                if (!ok) genericMelee.add(item.name + "/${profile.form.label}")
            }
            if (!SkillProfiles.isTableKnown(item.nameEn, item.name)) unknown.add(item.name)
        }

        val report = File("build/reports/skill-profiles.tsv")
        report.parentFile?.mkdirs()
        report.writeText(rows.toString())

        println("[TEST] 스킬 ${all.size}건 · 형태 ${byForm.size}종 · 모션 ${byMotion.size}종")
        println("[TEST] 속성 분포: " + byElement.entries.joinToString(" · ") { "${it.key.label} ${it.value}" })
        println("[TEST] 형태 분포: " + byForm.entries.sortedByDescending { it.value }.joinToString(" · ") { "${it.key.label} ${it.value}" })
        println("[TEST] 모션 분포: " + byMotion.entries.sortedByDescending { it.value }.take(18).joinToString(" · ") { "${it.key.label} ${it.value}" })
        println("[TEST] 표에 없는 스킬 ${unknown.size}건")
        println("[TEST] 근거 없이 번개가 된 스킬 ${lightningWithoutTag.size}건 $lightningWithoutTag")
        println("[TEST] 근거 없이 기본 공격이 된 스킬 ${genericMelee.size}건 $genericMelee")

        assertTrue("표에 없는 스킬: $unknown", unknown.isEmpty())
        assertTrue("번개로 잘못 몰린 스킬: $lightningWithoutTag", lightningWithoutTag.isEmpty())
        assertTrue("형태를 못 정한 스킬: $genericMelee", genericMelee.isEmpty())
        assertTrue("형태 종류가 너무 적다: ${byForm.size}", byForm.size >= 40)
        assertTrue("모션 종류가 너무 적다: ${byMotion.size}", byMotion.size >= 40)
        // 번개는 번개 태그가 붙은 스킬(54개)을 넘지 않아야 한다.
        assertTrue("번개가 너무 많다: ${byElement[SkillElement.LIGHTNING]}", (byElement[SkillElement.LIGHTNING] ?: 0) <= 60)
    }

    @Test
    fun cursesAndMarksAreNotExplosions() {
        val byName = items().associateBy { it.nameEn }
        val curses = listOf("Enfeeble", "Vulnerability", "Despair", "Temporal Chains", "Elemental Weakness")
        for (name in curses) {
            val item = byName.getValue(name)
            val profile = SkillProfiles.of(item)
            assertEquals("$name 은 저주다", SkillForm.CURSE, profile.form)
            assertEquals("$name 은 폭발이 아니다", SkillMotion.CURSE, profile.motion)
        }
        for (name in listOf("Sniper's Mark", "Voltaic Mark", "Freezing Mark", "Bloodhound's Mark")) {
            val profile = SkillProfiles.of(byName.getValue(name))
            assertEquals("$name 은 징표다", SkillForm.MARK, profile.form)
            assertEquals(SkillMotion.MARK, profile.motion)
        }
        // 폭발은 사술 폭발 하나뿐이다.
        val hexblast = SkillProfiles.of(byName.getValue("Hexblast"))
        assertEquals(SkillForm.HEX_BLAST, hexblast.form)
        assertEquals(SkillMotion.HEX_BURST, hexblast.motion)
        val exploders = items().filter { SkillProfiles.of(it).motion == SkillMotion.HEX_BURST }
        assertEquals("사술 폭발 외에 저주를 터뜨리는 스킬이 있다: ${exploders.map { it.name }}", 1, exploders.size)

        // 예전에 사술 폭발로 뭉개지던 카오스 지속 피해 스킬들
        assertEquals(SkillMotion.CHAOS_SPREAD, SkillProfiles.of(byName.getValue("Contagion")).motion)
        assertEquals(SkillMotion.CHAOS_BOLT, SkillProfiles.of(byName.getValue("Essence Drain")).motion)
        assertEquals(SkillMotion.GROUND_RUNE, SkillProfiles.of(byName.getValue("Profane Ritual")).motion)
        assertEquals(SkillMotion.ELEMENT_NOVA, SkillProfiles.of(byName.getValue("Bone Cage")).motion)
    }

    @Test
    fun minionsHaveDistinctRoles() {
        val byName = items().associateBy { it.nameEn }
        val expected = mapOf(
            "Skeletal Warrior" to MinionAttack.SWORD,
            "Skeletal Sniper" to MinionAttack.BOW,
            "Skeletal Arsonist" to MinionAttack.BOMB,
            "Skeletal Frost Mage" to MinionAttack.COLD_BOLT,
            "Skeletal Storm Mage" to MinionAttack.LIGHTNING_BOLT,
            "Skeletal Brute" to MinionAttack.MAUL,
            "Skeletal Reaver" to MinionAttack.AXE,
            "Skeletal Cleric" to MinionAttack.HEAL,
            "Raise Zombie" to MinionAttack.CLAW,
            "Bind Spectre" to MinionAttack.CHAOS_BOLT,
        )
        for ((name, attack) in expected) {
            val profile = SkillProfiles.of(byName.getValue(name))
            assertEquals("$name 은 소환 스킬이다", SkillForm.MINION, profile.form)
            val type = Minions.previewType(profile.minionKey, name)
            assertTrue("$name 의 소환수 타입이 없다", type != null)
            assertEquals("$name 의 공격 방식", attack, type!!.attack)
        }
        val summonAttacks = items()
            .mapNotNull { item -> SkillProfiles.of(item).takeIf { it.form == SkillForm.MINION } }
            .mapNotNull { Minions.previewType(it.minionKey, it.en) }
            .map { it.attack }
            .distinct()
        println("[TEST] 소환수 공격 방식 ${summonAttacks.size}종: " + summonAttacks.joinToString { it.label })
        assertTrue("소환수 행동이 너무 적다: $summonAttacks", summonAttacks.size >= 8)
    }

    @Test
    fun koreanNamesResolveThroughTheTable() {
        println("[TEST] lookup 석궁 사격 = " + SkillProfiles.tableLookup("", "석궁 사격"))
        println("[TEST] lookup 돌개바람 = " + SkillProfiles.tableLookup("", "돌개바람"))
        assertEquals(SkillForm.CROSSBOW, SkillProfiles.ofNames("", "석궁 사격").form)
        // 표의 사용 모션은 "기본 공격"이지만 쇠뇌는 볼트를 장전해 쏘는 제 동작을 쓴다.
        assertEquals(SkillMotion.CROSSBOW_SHOT, SkillMotions.detect("석궁 사격"))
        assertEquals(SkillMotion.TWISTER, SkillMotions.detect("Twister"))
    }

    @Test
    fun effectsNoLongerDefaultToLightning() {
        // 태그가 물리인 주문은 물리로 남는다.
        assertEquals(SkillEffectType.MELEE, SkillEffects.detect("Bone Cage", "뼈 창살", "주문 효과 범위 물리 지속시간 폭발"))
        assertEquals(SkillEffectType.MELEE, SkillEffects.detect(""))
        assertEquals(SkillEffectType.FIRE, SkillEffects.detect("시체 폭발", "Detonate Dead", "주문 효과 범위 물리 화염"))
        assertEquals(SkillEffectType.FIRE, SkillEffects.detect("Fireball", "화염구", "주문 투사체 화염"))
        assertEquals(SkillEffectType.ICE, SkillEffects.detect("Frostbolt", "서리 구체", "주문 투사체 냉기"))
        assertEquals(SkillEffectType.LIGHTNING, SkillEffects.detect("Arc", "연쇄 번개", "주문 투사체 번개 연쇄"))
        assertEquals(SkillEffectType.CHAOS, SkillEffects.detect("Contagion", "전염", "주문 효과 범위 카오스"))
    }
}
