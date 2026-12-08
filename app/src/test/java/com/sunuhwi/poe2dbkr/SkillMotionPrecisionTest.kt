package com.sunuhwi.poe2dbkr

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 스킬이 실제로 그렇게 동작하는지 확인한다.
 *
 * 소환수는 젬 설명대로 활을 쏘고·폭탄을 던지고·원소 탄환을 날리고·아군을 고쳐야 하고,
 * 저주는 폭발하지 않고 바닥 마법진과 저주 문양만 남겨야 하며, 사술 폭발만 저주를 터뜨린다.
 */
class SkillMotionPrecisionTest {

    private val catalog: Map<String, CatalogItem> by lazy {
        val root = JSONObject(File("src/main/assets/poe2db_kr.json").readText())
        val array = root.optJSONArray("items") ?: return@lazy emptyMap()
        val out = HashMap<String, CatalogItem>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            if (obj.optString("cat") != "skill_gem") continue
            val tags = ArrayList<String>()
            obj.optJSONArray("tags")?.let { arr -> for (t in 0 until arr.length()) tags.add(arr.optString(t)) }
            val stats = ArrayList<String>()
            obj.optJSONArray("stats")?.let { arr -> for (t in 0 until arr.length()) stats.add(arr.optString(t)) }
            val item = CatalogItem(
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
            out[item.nameEn] = item
        }
        out
    }

    private fun item(nameEn: String): CatalogItem = catalog.getValue(nameEn)

    private fun world(nameEn: String, seed: Long = 7L): BattleWorld {
        val stats = SkillPreview.statsOf(item(nameEn))
        return BattleWorld(stats, BattleMode.MAP, 1, false, null, preview = true, seed = seed).apply {
            player.x = 230f
            player.y = 400f
            for (m in minions) {
                m.x = (m.x + 45f).coerceIn(40f, 740f)
                m.y = m.y.coerceIn(90f, 600f)
            }
        }
    }

    private fun tick(world: BattleWorld, seconds: Double) {
        repeat((seconds * 60).toInt()) { world.update(1.0 / 60.0) }
    }

    @Test
    fun skeletalSniperShootsArrows() {
        val world = world("Skeletal Sniper")
        assertEquals("저격수는 활을 쏜다", MinionAttack.BOW, world.minions.first().type.attack)
        var arrows = 0
        repeat(60 * 4) {
            world.update(1.0 / 60.0)
            arrows = maxOf(arrows, world.projectiles.count { p -> p.kind == ProjKind.ARROW && p.minionOwner != null })
        }
        println("[TEST] 해골 저격수 화살=$arrows 소환수피해=${world.minionDamage.toLong()}")
        assertTrue("저격수가 화살을 쏘지 않았다", arrows > 0)
        assertTrue("저격수가 피해를 주지 않았다", world.minionDamage > 0.0)
    }

    @Test
    fun arsonistLobsBombsThatExplode() {
        val world = world("Skeletal Arsonist")
        assertEquals("방화범은 폭탄을 던진다", MinionAttack.BOMB, world.minions.first().type.attack)
        var bombs = 0
        var flames = 0
        repeat(60 * 5) {
            world.update(1.0 / 60.0)
            bombs = maxOf(bombs, world.projectiles.count { p -> p.kind == ProjKind.GRENADE && p.minionOwner != null })
            flames = maxOf(flames, world.effects.count { fx -> fx.kind == FxKind.OIL_FLAME || fx.kind == FxKind.IMPACT })
        }
        println("[TEST] 해골 방화범 폭탄=$bombs 화염=${flames} 소환수피해=${world.minionDamage.toLong()}")
        assertTrue("방화범이 폭탄을 던지지 않았다", bombs > 0)
        assertTrue("폭탄이 터지지 않았다", flames > 0)
        assertTrue("폭탄이 피해를 주지 않았다", world.minionDamage > 0.0)
    }

    @Test
    fun magesThrowTheirOwnElementBolts() {
        val frost = world("Skeletal Frost Mage")
        val storm = world("Skeletal Storm Mage")
        assertEquals(MinionAttack.COLD_BOLT, frost.minions.first().type.attack)
        assertEquals(MinionAttack.LIGHTNING_BOLT, storm.minions.first().type.attack)
        var stormBolts = 0
        var shocked = false
        repeat(60 * 4) {
            frost.update(1.0 / 60.0)
            storm.update(1.0 / 60.0)
            stormBolts = maxOf(stormBolts, storm.projectiles.count { p -> p.minionOwner != null })
            if (storm.enemies.any { it.shockT > 0f }) shocked = true
        }
        println("[TEST] 폭풍 마법사 탄환=$stormBolts 감전=$shocked 냉기피해=${frost.minionDamage.toLong()}")
        assertTrue("폭풍 마법사가 번개를 쏘지 않았다", stormBolts > 0)
        assertTrue("폭풍 마법사가 피해를 주지 않았다", storm.minionDamage > 0.0)
        assertTrue("서리 마법사가 피해를 주지 않았다", frost.minionDamage > 0.0)
    }

    @Test
    fun clericHealsInsteadOfAttacking() {
        val world = world("Skeletal Cleric")
        val cleric = world.minions.first { it.type.attack == MinionAttack.HEAL }
        val ally = world.minions.first { it.type.attack != MinionAttack.HEAL }
        ally.hp = ally.maxHp * 0.1
        var healed = false
        repeat(60 * 4) {
            world.update(1.0 / 60.0)
            if (ally.hp > ally.maxHp * 0.1) healed = true
        }
        println("[TEST] 성직자 치유=$healed 아군체력=${(ally.hp / ally.maxHp * 100).toInt()}% 성직자공격=${cleric.attackAnim}")
        assertTrue("성직자가 아군을 고치지 않았다", healed)
    }

    @Test
    fun warriorAndReaverUseMeleeWeapons() {
        val warrior = world("Skeletal Warrior")
        val reaver = world("Skeletal Reaver")
        assertEquals(MinionAttack.SWORD, warrior.minions.first().type.attack)
        assertEquals(MinionAttack.AXE, reaver.minions.first().type.attack)
        tick(warrior, 8.0)
        tick(reaver, 8.0)
        assertTrue("해골 전사가 피해를 주지 않았다", warrior.minionDamage > 0.0)
        assertTrue("해골 강탈자가 피해를 주지 않았다", reaver.minionDamage > 0.0)
    }

    @Test
    fun curseLeavesAMagicCircleAndNoDamage() {
        val world = world("Enfeeble")
        val dummy = world.enemies.first()
        val hpBefore = dummy.hp
        var sigils = 0
        var maxHex = 0f
        repeat(60 * 3) {
            world.update(1.0 / 60.0)
            sigils = maxOf(sigils, world.effects.count { fx -> fx.kind == FxKind.SIGIL })
            maxHex = maxOf(maxHex, dummy.hexT)
        }
        println("[TEST] 쇠약화 저주지속=$maxHex 마법진=$sigils 허수아비피해=${(hpBefore - dummy.hp).toLong()}")
        assertTrue("저주가 걸리지 않았다", maxHex > 0f)
        assertTrue("저주가 피해를 주면 안 된다", hpBefore - dummy.hp < 1.0)
        assertTrue("저주 마법진이 보이지 않는다", sigils > 0)
        assertEquals("저주는 폭발 모션이 아니다", SkillMotion.CURSE, world.stats.motion)
    }

    @Test
    fun markIsAHeadMarkerNotAnExplosion() {
        val world = world("Sniper's Mark")
        val dummy = world.enemies.first()
        var marks = 0
        var maxMark = 0f
        repeat(60 * 3) {
            world.update(1.0 / 60.0)
            marks = maxOf(marks, world.effects.count { fx -> fx.kind == FxKind.MARK })
            maxMark = maxOf(maxMark, dummy.markT)
        }
        println("[TEST] 저격수의 징표 지속=$maxMark 표식=$marks")
        assertTrue("징표가 찍히지 않았다", maxMark > 0f)
        assertTrue("징표 이펙트가 없다", marks > 0)
    }

    @Test
    fun hexblastDetonatesAnExpiredCurse() {
        val hexblast = item("Hexblast")
        val profile = SkillProfiles.of(hexblast)
        assertEquals(SkillMotion.HEX_BURST, profile.motion)
        val base = SkillPreview.statsOf(hexblast)
        // 저주를 먼저 걸고 사술 폭발로 터뜨리는 순서를 봇에게 맡긴다.
        val combo = listOf(
            ComboStep("쇠약화", SkillMotion.CURSE, ComboRole.CURSE),
            ComboStep("사술 폭발", SkillMotion.HEX_BURST, ComboRole.MAIN),
        )
        val world = BattleWorld(base.copy(combo = combo), BattleMode.MAP, 1, false, null, preview = true, seed = 5L)
        val dummy = world.enemies.first()
        var sawHex = false
        var sawDetonation = false
        var detonationDamage = 0.0
        repeat(60 * 20) {
            world.update(1.0 / 60.0)
            if (dummy.hexT > 0f) sawHex = true
            if (sawHex && dummy.hexT <= 0f && !sawDetonation) {
                sawDetonation = true
                detonationDamage = world.damageDealt
            }
        }
        println("[TEST] 사술 폭발 저주=$sawHex 기폭=$sawDetonation 피해=${detonationDamage.toLong()}")
        assertTrue("저주가 걸리지 않았다", sawHex)
        assertTrue("사술 폭발이 저주를 기폭하지 않았다", sawDetonation)
        assertTrue("사술 폭발이 피해를 주지 않았다", world.damageDealt > 0.0)
    }

    @Test
    fun eachElementUsesItsOwnShape() {
        val cases = mapOf(
            "Bone Cage" to SkillMotion.ELEMENT_NOVA,
            "Detonate Dead" to SkillMotion.ELEMENT_BURST,
            "Lightning Bolt" to SkillMotion.LIGHTNING_STRIKE,
            "Firestorm" to SkillMotion.SKY_BOMBARD,
            "Flame Wall" to SkillMotion.FLAME_WALL,
            "Orb of Storms" to SkillMotion.SPELL_ORB,
            "Gas Arrow" to SkillMotion.POISON_SHOT,
            "Shockwave Totem" to SkillMotion.TOTEM,
            "Fire Trap" to SkillMotion.TRAP,
            "Whirling Blades" to SkillMotion.ETHEREAL_KNIVES,
            "Earthquake" to SkillMotion.SLAM,
            "Leap Slam" to SkillMotion.LEAP_SLAM,
            "Sunder" to SkillMotion.FISSURE,
            "Arc" to SkillMotion.CHAIN_BOLT,
            "Frostbolt" to SkillMotion.FROST_BOLT,
            "Fireball" to SkillMotion.FIREBALL,
            "Essence Drain" to SkillMotion.CHAOS_BOLT,
            "Spark" to SkillMotion.SPARK,
            "Shield Charge" to SkillMotion.SHIELD_CHARGE,
            "Spearfield" to SkillMotion.FISSURE,
        )
        for ((name, motion) in cases) {
            assertEquals(name, motion, SkillProfiles.of(item(name)).motion)
        }
    }

    @Test
    fun nonLightningSkillsNeverPaintLightning() {
        val light = mutableListOf<String>()
        for ((name, entry) in catalog) {
            val profile = SkillProfiles.of(entry)
            if (profile.element == SkillElement.LIGHTNING) continue
            if (profile.element.fx == SkillEffectType.LIGHTNING) light.add(name)
        }
        println("[TEST] 번개가 아닌데 번개 이펙트인 스킬 ${light.size}건 $light")
        assertTrue(light.isEmpty())
    }
}
