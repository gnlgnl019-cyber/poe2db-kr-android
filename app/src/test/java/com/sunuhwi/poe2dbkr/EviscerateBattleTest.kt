package com.sunuhwi.poe2dbkr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot

/**
 * 내장 적출(Eviscerate) 전투 동작 검증.
 *
 * 공격할 때마다 근처의 살아 있는 적 옆으로 순간이동해 베는지, 여러 적 사이를 옮겨 다니며
 * 처치하는지, 단일 보스 주변을 번갈아 도는지, 낮은 공속에서도 초당 6회 이상으로 이어지고
 * 6.524회/초(PoB V4 실측)에서는 그 속도를 그대로 따르는지 확인한다.
 */
class EviscerateBattleTest {

    private fun evisStats(
        skill: String = "내장 적출",
        aps: Double = 6.524,
        dps: Double = 169_162.0,
        form: AttackForm = AttackForm.MELEE,
        weapon: WeaponVisualType = WeaponVisualType.SWORD,
        life: Double = 12_000.0,
    ) = BattlePlayerStats(
        className = "Duelist · Master at Arms",
        skillName = skill,
        fx = SkillEffectType.MELEE,
        weapon = weapon,
        form = form,
        dps = dps,
        aps = aps,
        critChance = 7.5,
        critMulti = 200.0,
        life = life,
        es = 0.0,
        physRed = 60.0,
        evade = 10.0,
        fireRes = 75.0,
        coldRes = 75.0,
        lightRes = 70.0,
        chaosRes = 75.0,
        ehp = 134_938.0,
        dpsBase = dps,
    )

    private fun tick(world: BattleWorld, seconds: Double, dt: Double = 1.0 / 60.0) {
        repeat((seconds / dt).toInt()) { world.update(dt) }
    }

    private fun nearestAliveDistance(world: BattleWorld): Float? {
        val alive = world.enemies.filter { it.alive && it.hp > 0.0 }
        if (alive.isEmpty()) return null
        return alive.minOf { hypot(it.x - world.player.x, it.y - world.player.y) }
    }

    @Test
    fun eviscerateSkillIsRecognised() {
        assertTrue(MeleeMotion.isEviscerate("내장 적출"))
        assertTrue(MeleeMotion.isEviscerate("Eviscerate"))
        assertFalse(MeleeMotion.isEviscerate("Boneshatter"))
        assertFalse(MeleeMotion.isEviscerate("Flicker Strike"))
        assertTrue(evisStats().eviscerate)
        assertFalse(evisStats(skill = "Flicker Strike").eviscerate)
        assertFalse("점멸 타격 판정과 섞이면 안 된다", evisStats().flicker)
    }

    @Test
    fun teleportsNextToEnemiesEveryStrikeAndLeavesBloodTrail() {
        // 적이 여러 마리 살아 있도록 한 방 피해를 낮춘다.
        val world = BattleWorld(evisStats(aps = 6.524, dps = 4_000.0), BattleMode.MAP, 14, false, null, seed = 31L)
        val startX = world.player.x
        val startY = world.player.y
        var sawAfterImage = false
        var sawStreak = false
        var sawSlash = false
        var sawThrust = false
        var lastStrikes = 0
        var maxLandingDistance = 0f
        val visited = HashSet<Enemy>()
        repeat(180) {
            world.update(1.0 / 60.0)
            if (world.effects.any { it.kind == FxKind.AFTERIMAGE }) sawAfterImage = true
            if (world.effects.any { it.kind == FxKind.STREAK }) sawStreak = true
            if (world.effects.any { it.kind == FxKind.SLASH }) sawSlash = true
            if (world.effects.any { it.kind == FxKind.THRUST }) sawThrust = true
            if (world.eviscerateStrikes > lastStrikes) {
                lastStrikes = world.eviscerateStrikes
                val d = nearestAliveDistance(world)
                if (d != null) maxLandingDistance = maxOf(maxLandingDistance, d)
                world.enemies.filter { it.alive }.minByOrNull { hypot(it.x - world.player.x, it.y - world.player.y) }
                    ?.let { visited.add(it) }
            }
        }
        println("[TEST] 내장 적출 strikes=${world.eviscerateStrikes} attacks=${world.player.attackCount} pos=${world.player.x},${world.player.y} visited=${visited.size} maxLanding=$maxLandingDistance")
        assertTrue("내장 적출이 공격하지 않았다", world.player.attackCount > 0)
        assertEquals("적중 횟수와 순간이동 횟수가 다르다", world.player.attackCount, world.eviscerateStrikes)
        assertTrue("도착 지점이 적 옆이 아니다 (최대 $maxLandingDistance)", maxLandingDistance in 1f..80f)
        assertTrue("이동 거리가 없어 순간이동으로 보이지 않는다", hypot(world.player.x - startX, world.player.y - startY) > 0f)
        assertTrue("여러 적을 찾아 옮겨 다니지 않았다: ${visited.size}", visited.size >= 3)
        assertTrue("잔상 이펙트가 없다", sawAfterImage)
        assertTrue("혈빛 궤적 이펙트가 없다", sawStreak)
        assertTrue("베기 검기 이펙트가 없다", sawSlash)
        assertTrue("적출 찌르기 이펙트가 없다", sawThrust)
        assertTrue("피해를 주지 않았다", world.damageDealt > 0.0)
    }

    @Test
    fun keepsSweepingMapsAtHighSpeed() {
        // V4 PoB 공속 그대로: 6.524회/초. 한 방 피해가 커서 맵 몬스터가 빨리 죽도록 DPS를 올려 둔다.
        val world = BattleWorld(evisStats(aps = 6.524, dps = 900_000.0), BattleMode.MAP, 30, false, null, seed = 77L)
        tick(world, 3.0)
        println("[TEST] V4 속도 3초 strikes=${world.eviscerateStrikes} kills=${world.kills}/${world.totalEnemies} dmg=${world.damageDealt.toLong()}")
        // 0.3초 첫 공격 뒤 약 6.524회/초 → 3초 동안 17~18타 근처
        assertTrue("고공속에서 타격이 씹혔다: ${world.eviscerateStrikes}", world.eviscerateStrikes >= 15)
        assertTrue("타격이 너무 많다: ${world.eviscerateStrikes}", world.eviscerateStrikes <= 20)
        assertTrue("처치가 이어지지 않았다", world.kills >= 2)
        assertTrue("피해가 무한·NaN", world.damageDealt.isFinite() && world.damageDealt > 0.0)
        assertTrue("플레이어 좌표가 이상하다", world.player.x.isFinite() && world.player.y.isFinite())
    }

    @Test
    fun sixtyFramesPerSecondAtV4SpeedHasNoSkippedStrikes() {
        // 60프레임/초에서 0.153초 간격이면 매 타격 사이에 약 9프레임이 있어 건너뜀이 없다.
        val world = BattleWorld(evisStats(aps = 6.524, dps = 2_000.0), BattleMode.MAP, 30, false, null, seed = 5L)
        var last = 0
        val gaps = ArrayList<Int>()
        var since = 0
        repeat(120) {
            world.update(1.0 / 60.0)
            since++
            if (world.eviscerateStrikes > last) {
                last = world.eviscerateStrikes
                if (gaps.isNotEmpty() || last > 1) gaps.add(since)
                since = 0
            }
        }
        println("[TEST] 타격 간 프레임 간격=${gaps.take(10)} 총 ${world.eviscerateStrikes}타")
        assertTrue("2초 동안 타격이 부족하다: ${world.eviscerateStrikes}", world.eviscerateStrikes >= 10)
        assertTrue("한 프레임에 여러 번 튀었다: $gaps", gaps.none { it <= 1 })
        assertTrue("타격 간격이 제각각이다: $gaps", gaps.all { it in 7..12 })
    }

    @Test
    fun lowAttackSpeedStillFeelsFastAndKeepsDps() {
        // 공속 1.0짜리 빌드라도 초당 6회 이상으로 이어져야 하고, 전체 DPS는 PoB 값과 같아야 한다.
        val low = BattleWorld(evisStats(aps = 1.0, dps = 60_000.0), BattleMode.MAP, 30, false, null, seed = 11L)
        tick(low, 2.0)
        println("[TEST] 저공속 strikes=${low.eviscerateStrikes} dmg=${low.damageDealt.toLong()}")
        assertTrue("저공속에서 연타가 느리다: ${low.eviscerateStrikes}", low.eviscerateStrikes >= 10)
        assertTrue("저공속이지만 최소 속도 이상으로 친다: ${low.eviscerateStrikes}", low.eviscerateStrikes <= 13)
        // 2초 × 60,000 = 120,000 근처 (막타 초과 피해·처치로 조금 다를 수 있다)
        assertTrue("DPS가 PoB 값과 크게 어긋난다: ${low.damageDealt.toLong()}", low.damageDealt in 70_000.0..190_000.0)
    }

    @Test
    fun singleBossTeleportsAroundItsSides() {
        val world = BattleWorld(evisStats(aps = 6.524, dps = 1_500.0, life = 200_000.0), BattleMode.BOSS, 1, false, BossPresets.ALL[0], seed = 19L)
        val boss = world.enemies.first()
        val sides = HashSet<Int>()
        var lastStrikes = 0
        repeat(240) {
            world.update(1.0 / 60.0)
            if (world.eviscerateStrikes > lastStrikes) {
                lastStrikes = world.eviscerateStrikes
                val a = atan2(world.player.y - boss.y, world.player.x - boss.x)
                sides.add(kotlin.math.floor(((a + Math.PI) / (Math.PI * 2.0) * 8.0)).toInt().coerceIn(0, 7))
            }
        }
        println("[TEST] 보스 주변 방향=${sides.sorted()} strikes=${world.eviscerateStrikes} dist=${hypot(world.player.x - boss.x, world.player.y - boss.y)}")
        assertTrue("보스를 공격하지 않았다", world.eviscerateStrikes >= 15)
        assertTrue("보스 주변을 돌지 않고 한 자리에만 섰다: $sides", sides.size >= 2)
        val d = hypot(world.player.x - boss.x, world.player.y - boss.y)
        assertTrue("보스 옆에 붙지 않았다: $d", d in 20f..70f)
    }

    @Test
    fun noEnemiesDoesNotCrashOrMovePlayer() {
        val world = BattleWorld(evisStats(), BattleMode.MAP, 1, false, null, seed = 3L)
        world.enemies.forEach { it.alive = false; it.hp = 0.0 }
        val x = world.player.x
        val y = world.player.y
        repeat(120) { world.update(1.0 / 60.0) }
        println("[TEST] 적 없음 state=${world.state} strikes=${world.eviscerateStrikes} pos=${world.player.x},${world.player.y}")
        assertEquals("적이 없는데 순간이동 타격을 했다", 0, world.eviscerateStrikes)
        assertTrue("좌표가 무한·NaN", world.player.x.isFinite() && world.player.y.isFinite())
        assertEquals(x, world.player.x, 0.001f)
        assertEquals(y, world.player.y, 0.001f)
    }

    @Test
    fun landingPositionIsClampedInsideTheScreen() {
        // 적을 화면 구석에 몰아넣어도 도착 좌표가 화면 밖으로 나가면 안 된다.
        val world = BattleWorld(evisStats(aps = 6.524, dps = 1_500.0), BattleMode.MAP, 6, false, null, seed = 23L)
        world.enemies.forEachIndexed { i, e ->
            e.x = if (i % 2 == 0) 1f else BattleWorld.W - 1f
            e.y = if (i % 2 == 0) 1f else BattleWorld.H - 1f
        }
        var minX = Float.MAX_VALUE
        var maxX = Float.MIN_VALUE
        var minY = Float.MAX_VALUE
        var maxY = Float.MIN_VALUE
        repeat(120) {
            world.update(1.0 / 60.0)
            minX = minOf(minX, world.player.x)
            maxX = maxOf(maxX, world.player.x)
            minY = minOf(minY, world.player.y)
            maxY = maxOf(maxY, world.player.y)
        }
        println("[TEST] 경계 strikes=${world.eviscerateStrikes} x=$minX..$maxX y=$minY..$maxY")
        assertTrue("공격이 없다", world.eviscerateStrikes > 0)
        assertTrue("화면 왼쪽 밖으로 나갔다: $minX", minX >= 44f)
        assertTrue("화면 오른쪽 밖으로 나갔다: $maxX", maxX <= BattleWorld.W - 44f)
        assertTrue("화면 위쪽 밖으로 나갔다: $minY", minY >= 84f)
        assertTrue("화면 아래쪽 밖으로 나갔다: $maxY", maxY <= BattleWorld.H - 34f)
        assertTrue("좌표가 무한·NaN", world.player.x.isFinite() && world.player.y.isFinite())
    }

    @Test
    fun nonMeleeFormDoesNotTeleport() {
        // 활 빌드에 잘못 붙어도 활 사격은 그대로 활 사격이어야 한다.
        val world = BattleWorld(evisStats(skill = "내장 적출", form = AttackForm.BOW, weapon = WeaponVisualType.BOW, aps = 2.0), BattleMode.MAP, 12, false, null, seed = 7L)
        tick(world, 2.0)
        println("[TEST] 활 형태 strikes=${world.eviscerateStrikes} attacks=${world.player.attackCount}")
        assertEquals("근접 형태가 아닌데 순간이동 타격을 했다", 0, world.eviscerateStrikes)
        assertTrue("공격은 이어져야 한다", world.player.attackCount > 0)
    }

    private val v4Build: PobBuild by lazy {
        Pob.parseXml(File("src/test/resources/pob_v4_20261224.xml").readText())
    }

    @Test
    fun v4PobParsesAndDrivesEviscerateBattle() {
        val dict = KrDict.parse(File("src/main/assets/poe2_kr_i18n.json").readText())
        assertEquals("Duelist", v4Build.className)
        assertEquals("Master at Arms", v4Build.ascendClassName)
        assertEquals(89, v4Build.level)
        val calc = PobCalculator.compute(v4Build, emptyMap())
        println("[TEST] V4 calc main=${calc.mainSkill} dps=${calc.dpsNow} apsBase=${calc.apsBase} apsNow=${calc.apsNow} ehp=${calc.ehpNow}")
        assertTrue("V4 DPS가 무한·다르다", calc.dpsNow.isFinite() && calc.dpsNow > 100_000.0)
        assertTrue("V4 PoB 공속(Speed)을 읽지 못했다: ${calc.apsBase}", calc.apsBase.isFinite() && abs(calc.apsBase - 6.524) < 0.05)
        val stats = BattleSetup.statsFor(v4Build, dict = dict)
        assertNotNull("V4 전투 수치를 만들지 못했다", stats)
        stats!!
        println("[TEST] V4 battle skill=${stats.skillName} dps=${stats.dps} aps=${stats.aps} eviscerate=${stats.eviscerate}")
        assertTrue("V4 주력 스킬이 내장 적출이 아니다: ${stats.skillName}", stats.skillName.contains("내장") || stats.skillName.contains("Eviscerate", true))
        assertTrue("V4 공속이 6.5 부근이 아니다: ${stats.aps}", abs(stats.aps - 6.524) < 0.05)
        val world = BattleWorld(stats, BattleMode.MAP, 25, false, null, seed = 9L)
        tick(world, 2.0)
        println("[TEST] V4 전투 strikes=${world.eviscerateStrikes} kills=${world.kills} dmg=${world.damageDealt.toLong()} state=${world.state}")
        assertTrue("V4 전투에서 내장 적출 순간이동 타격이 없었다", world.eviscerateStrikes >= 9)
        assertEquals(world.player.attackCount, world.eviscerateStrikes)
        assertTrue("V4 전투 피해가 무한·NaN", world.damageDealt.isFinite() && world.damageDealt > 0.0)
    }
}
