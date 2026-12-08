package com.sunuhwi.poe2dbkr

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 스킬 상세의 모션 미리보기 확인.
 *
 * 카탈로그 항목 하나로 연습장이 서고, 허수아비가 쓰러지지 않으며, 고른 스킬의 모션으로
 * 계속 시전하는지 본다. 카탈로그 전체 스킬이 어떤 모션으로 갈리는지도 함께 센다.
 */
class SkillPreviewTest {

    private fun item(name: String, nameEn: String, tags: List<String> = emptyList()): CatalogItem =
        CatalogItem(
            name = name,
            nameEn = nameEn,
            cat = "skill_gem",
            catLabel = "스킬 젬",
            tags = tags,
            summary = "",
            meta = "",
            stats = emptyList(),
            icon = "",
            url = "https://poe2db.tw/kr/example",
        )

    @Test
    fun knownSkillsKeepTheirOwnMotion() {
        assertEquals(SkillMotion.COMET, SkillPreview.motionOf(item("혜성", "Comet")))
        assertEquals(SkillMotion.SPARK, SkillPreview.motionOf(item("전기불꽃", "Spark")))
        assertEquals(SkillMotion.TORNADO_SHOT, SkillPreview.motionOf(item("회오리 사격", "Tornado Shot")))
        assertEquals(SkillMotion.BARRAGE, SkillPreview.motionOf(item("연발 사격", "Barrage")))
        assertEquals(SkillMotion.SUMMON, SkillPreview.motionOf(item("해골 저격수", "Skeletal Sniper")))
        // 전염은 사술 폭발이 아니라 대상에게 붙어 퍼지는 카오스 지속 피해다.
        assertEquals(SkillMotion.CHAOS_SPREAD, SkillPreview.motionOf(item("전염", "Contagion")))
        assertEquals(SkillMotion.CURSE, SkillPreview.motionOf(item("쇠약화", "Enfeeble")))
    }

    @Test
    fun weaponAndFormFollowTheMotion() {
        val arrow = item("번개 화살", "Lightning Arrow")
        assertEquals(SkillMotion.LIGHTNING_ARROW, SkillPreview.motionOf(arrow))
        assertEquals(WeaponVisualType.BOW, SkillPreview.weaponOf(SkillMotion.LIGHTNING_ARROW, SkillEffectType.LIGHTNING, arrow))
        assertEquals(AttackForm.BOW, SkillPreview.statsOf(arrow).form)

        val punch = item("주먹질", "Punch")
        assertEquals(AttackForm.UNARMED, SkillPreview.statsOf(punch).form)

        val slam = item("뼈 박살", "Boneshatter")
        assertEquals(WeaponVisualType.MACE, SkillPreview.weaponOf(SkillMotion.SLAM, SkillEffectType.MELEE, slam))
    }

    @Test
    fun dummyStandsStillAndNeverFalls() {
        val world = SkillPreview.world(item("화염구", "Fireball"), seed = 11L)
        assertEquals(1, world.enemies.size)
        val dummy = world.enemies.first()
        val startX = dummy.x
        val startY = dummy.y

        var effectsSeen = 0
        var casts = 0
        repeat(60 * 10) {
            world.update(1.0 / 60.0)
            casts = world.player.attackCount
            if (world.effects.isNotEmpty() || world.projectiles.isNotEmpty()) effectsSeen++
        }

        assertEquals(startX, dummy.x, 0.01f)
        assertEquals(startY, dummy.y, 0.01f)
        assertTrue("허수아비가 쓰러지면 안 된다", dummy.alive)
        assertEquals(BattleWorld.State.RUNNING, world.state)
        assertTrue("시전이 이어져야 한다 ($casts)", casts >= 5)
        assertTrue("스킬 이펙트가 보여야 한다", effectsSeen > 30)
    }

    @Test
    fun everyActiveSkillBuildsAPlayablePreview() {
        val root = JSONObject(File("src/main/assets/poe2db_kr.json").readText())
        val items = root.optJSONArray("items") ?: return
        var total = 0
        var named = 0
        val generic = ArrayList<String>()
        val byMotion = LinkedHashMap<SkillMotion, Int>()
        val samples = ArrayList<String>()
        val onePerMotion = LinkedHashMap<SkillMotion, CatalogItem>()
        for (index in 0 until items.length()) {
            val obj = items.optJSONObject(index) ?: continue
            if (obj.optString("cat") != "skill_gem") continue
            val entry = item(obj.optString("name"), obj.optString("nameEn"))
            val motion = SkillPreview.motionOf(entry)
            val stats = SkillPreview.statsOf(entry)
            total++
            if (motion == SkillMotion.DEFAULT) generic.add(entry.name) else named++
            byMotion[motion] = (byMotion[motion] ?: 0) + 1
            onePerMotion.getOrPut(motion) { entry }
            if (samples.size < 20) samples.add("${entry.name}→${motion.label}")
            assertTrue(entry.name + " 공격 속도", stats.aps > 0.5)
            assertTrue(entry.name + " 스킬 이름", stats.skillName.isNotBlank())
            assertTrue(entry.name + " 이펙트", stats.fx in SkillEffectType.values())
        }
        println("[TEST] 모션 지정 $named / $total · 기본 동작 ${generic.size}")
        println("[TEST] 기본 동작으로 남은 스킬 예시: " + generic.take(24))
        println("[TEST] 모션 분포: " + byMotion.entries.sortedByDescending { it.value }.joinToString(" · ") { "${it.key.label} ${it.value}" })
        println("[TEST] 예시: " + samples.joinToString(" · "))
        assertTrue(total > 400)
        assertTrue("모션 지정 비율이 너무 낮다: $named / $total", named * 100 / total >= 70)

        // 모션이 하나라도 빠지면 돌리다가 예외가 난다 — 모션마다 대표 스킬 하나씩을 2초 돌려 본다.
        var casted = 0
        for ((motion, entry) in onePerMotion) {
            val world = SkillPreview.world(entry, seed = 31L + motion.ordinal)
            repeat(120) { world.update(1.0 / 60.0) }
            assertEquals("${motion.label} 연습장이 끝나면 안 된다", BattleWorld.State.RUNNING, world.state)
            assertTrue("${motion.label} 허수아비", world.enemies.all { it.alive })
            if (world.player.attackCount > 0) casted++
        }
        println("[TEST] 모션 ${onePerMotion.size}종 중 시전이 확인된 것 $casted")
        assertEquals("모든 모션에서 시전해야 한다", onePerMotion.size, casted)
    }
}
