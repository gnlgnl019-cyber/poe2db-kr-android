package com.sunuhwi.poe2dbkr

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.abs
import kotlin.math.hypot

/**
 * 1.0(Conquerors of Wraeclast) 자료와 새 스킬 동작 확인.
 *
 * 카탈로그에 실제로 들어간 스킬 젬 이름을 그대로 읽어, 모든 이름이 한글이고
 * 모든 스킬이 제 모션을 가지는지 본다. 전투 쪽은 새 모션마다 한 번씩 돌려
 * 피해가 들어가고 이펙트가 남는지, 그리고 덫·깃발·소환·칼날·은신처럼
 * 시간을 두고 벌어지는 동작이 실제로 그렇게 도는지 확인한다.
 */
class ConquerorsUpdateTest {

    private val entries: List<JSONObject> by lazy {
        val file = File("src/main/assets/poe2db_kr.json")
        assertTrue("카탈로그 파일이 없다: ${file.absolutePath}", file.isFile)
        val root = JSONObject(file.readText())
        val items = root.optJSONArray("items")
        assertTrue("카탈로그에 항목이 없다", items != null && items.length() > 0)
        (0 until items!!.length()).mapNotNull { items.optJSONObject(it) }
    }

    private val dictionary: Map<String, String> by lazy {
        val file = File("src/main/assets/poe2_kr_i18n.json")
        val root = JSONObject(file.readText())
        val gems = root.optJSONArray("gems")
        val out = HashMap<String, String>()
        val rows = gems ?: return@lazy out
        for (i in 0 until rows.length()) {
            val row = rows.optJSONArray(i) ?: continue
            out[row.getString(0).lowercase()] = row.getString(1)
        }
        out
    }

    private fun stats(
        skill: String,
        fx: SkillEffectType = SkillEffectType.MELEE,
        weapon: WeaponVisualType = WeaponVisualType.SWORD,
        form: AttackForm = AttackForm.MELEE,
        dps: Double = 420_000.0,
        aps: Double = 2.2,
        plantBloom: Boolean = false,
    ) = BattlePlayerStats(
        className = "Shadow",
        skillName = skill,
        fx = fx,
        weapon = weapon,
        form = form,
        dps = dps,
        aps = aps,
        critChance = 20.0,
        critMulti = 240.0,
        life = 3_000.0,
        es = 300.0,
        physRed = 20.0,
        evade = 20.0,
        fireRes = 70.0,
        coldRes = 70.0,
        lightRes = 70.0,
        chaosRes = 0.0,
        ehp = 18_000.0,
        dpsBase = dps,
        plantBloom = plantBloom,
    )

    private fun world(skill: String, fx: SkillEffectType = SkillEffectType.MELEE, plantBloom: Boolean = false) =
        BattleWorld(stats(skill, fx = fx, plantBloom = plantBloom), BattleMode.MAP, 18, false, null)

    // ------------------------------------------------------------ 자료

    @Test
    fun catalogCarriesTheNewSkillsSupportsAndItems() {
        val skills = entries.filter { it.getString("cat") == "skill_gem" }.map { it.getString("name") }
        val supports = entries.filter { it.getString("cat") == "support_gem" }.map { it.getString("name") }
        val uniques = entries.filter { it.getString("cat") == "unique" }.map { it.getString("name") }
        println("[TEST] 스킬 ${skills.size} · 보조 ${supports.size} · 유니크 ${uniques.size}")
        // 0.5.5에서 새로 올라온 젬
        assertTrue("악마 신관이 없다", skills.contains("악마 신관"))
        assertTrue("연막이 없다", skills.contains("연막"))
        assertTrue("재빠른 성장이 없다", supports.contains("재빠른 성장"))
        assertFalse("옛 이름 가속된 성장이 남아 있다", supports.contains("가속된 성장"))
        // 1.0 스킬·보조
        listOf("독사 강타", "회오리바람", "칼날 소용돌이", "영체 단검", "다트 덫", "카루이 깃발", "고르의 성약").forEach {
            assertTrue("1.0 스킬 $it 이 없다", skills.contains(it))
        }
        listOf("원소 관통", "열린 상처", "바람 칼날", "은닉").forEach {
            assertTrue("1.0 보조 $it 이 없다", supports.contains(it))
        }
        // 1.0 유니크·화폐
        listOf("카옴의 뿌리", "공성 파괴자", "무너진 대형", "바람을 찢는 자").forEach {
            assertTrue("1.0 유니크 $it 이 없다", uniques.contains(it))
        }
        val currency = entries.filter { it.getString("cat") == "currency" }.map { it.getString("name") }
        assertTrue("1.0 제작 화폐가 없다", currency.contains("진홍 가죽") && currency.contains("코마키의 혈병"))
        // 모든 항목에 원본 주소가 있다
        assertTrue("주소 없는 항목이 있다", entries.all { it.getString("url").startsWith("https://poe2db.tw/kr/") })
    }

    @Test
    fun skillNamesAreKoreanAndHaveTheirOwnMotion() {
        val skills = entries.filter { it.getString("cat") == "skill_gem" }
        val english = skills.map { it.getString("name") }.filter { name -> name.any { it in 'a'..'z' } }
        assertTrue("영문 이름이 남아 있다: $english", english.isEmpty())
        // 기본 공격(DEFAULT)은 무기를 든 평타·활·쇠뇌에만 남는다. 나머지는 동작이 정해져야 한다.
        val fallback = skills.map { it.getString("name") }.filter { name ->
            val form = SkillProfiles.ofNames(name).form
            SkillMotions.detect(name) == SkillMotion.DEFAULT &&
                form != SkillForm.STRIKE && form != SkillForm.BOW && form != SkillForm.CROSSBOW
        }
        println("[TEST] 기본 공격으로 떨어지는 스킬 ${fallback.size}건 ${fallback.take(12)}")
        assertTrue("모션을 못 정한 스킬: $fallback", fallback.isEmpty())
    }

    @Test
    fun dictionaryKnowsTheNewGems() {
        listOf("Demon Magus", "Blade Vortex", "Cyclone", "Viper Strike", "Overchannel", "Elemental Penetration").forEach {
            assertTrue("사전에 $it 이 없다", dictionary.containsKey(it.lowercase()))
        }
        assertEquals("재빠른 성장", dictionary["accelerated growth"])
        assertEquals("악마 신관", dictionary["demon magus"])
    }

    @Test
    fun newSupportsAreNotMistakenForActiveSkills() {
        listOf("Amplification", "Open Wound", "Wind Blades", "Conceal", "Malignant Growth", "Elemental Penetration").forEach {
            assertTrue("$it 을 보조 젬으로 보지 않는다", SupportGems.byName(it))
        }
    }

    @Test
    fun supportGemsReachTheBattleNumbers() {
        val plain = TestBuilds.build(
            className = "Shadow",
            groups = listOf(listOf("Viper Strike", "Martial Tempo")),
        )
        val withSupports = TestBuilds.build(
            className = "Shadow",
            groups = listOf(listOf("Viper Strike", "Martial Tempo", "Elemental Penetration", "Amplification")),
        )
        val plainStats = BattleSetup.statsFor(plain)
        val supportStats = BattleSetup.statsFor(withSupports)
        println(
            "[TEST] 보조 없음 관통=${plainStats?.penetratePct} 감전=${plainStats?.ailmentMagnitudePct} / " +
                "보조 있음 관통=${supportStats?.penetratePct} 감전=${supportStats?.ailmentMagnitudePct}",
        )
        assertTrue("원소 관통 보조를 읽지 못했다", (supportStats?.penetratePct ?: 0.0) > 0.0)
        assertTrue("증폭 보조를 읽지 못했다", (supportStats?.ailmentMagnitudePct ?: 0.0) > (plainStats?.ailmentMagnitudePct ?: 0.0))
    }

    // ------------------------------------------------------------ 모션 자세

    private fun poseAt(motion: SkillMotion, phase: Float, form: AttackForm = AttackForm.MELEE): SkeletonJoints {
        val attack = (1f - phase).coerceIn(0f, 1f)
        val pose = SkillPoses.pose(motion, form, attack, 0f, false, 0f)
        return SkillPoses.skeleton(200f, 500f, 1.62f, pose, 0f)
    }

    @Test
    fun newMotionsHaveDistinctArticulatedPoses() {
        val motions = listOf(
            SkillMotion.SLAM, SkillMotion.LEAP_SLAM, SkillMotion.FISSURE, SkillMotion.CLEAVE,
            SkillMotion.STAB, SkillMotion.SPEAR_THRUST, SkillMotion.SPEAR_THROW, SkillMotion.SHIELD_CHARGE,
            SkillMotion.STAFF_SPIN, SkillMotion.FLAIL_SWING, SkillMotion.PUNCH, SkillMotion.WAR_CRY,
            SkillMotion.BANNER, SkillMotion.ARROW_RAIN, SkillMotion.POISON_SHOT, SkillMotion.CROSSBOW_VOLLEY,
            SkillMotion.CHAIN_BOLT, SkillMotion.FROST_BOLT, SkillMotion.FLAME_WALL, SkillMotion.CHANNEL_BEAM,
            SkillMotion.HOLY_BURST, SkillMotion.HEX_BURST, SkillMotion.SUMMON, SkillMotion.COMMAND,
            SkillMotion.AURA_PULSE, SkillMotion.TRAP, SkillMotion.BLADE_VORTEX, SkillMotion.ETHEREAL_KNIVES,
            SkillMotion.CYCLONE, SkillMotion.SHADOW_DASH, SkillMotion.DARKNESS, SkillMotion.COVENANT,
            SkillMotion.WIND_BLADE,
        )
        val signatures = motions.associateWith { motion ->
            var sig = 0f
            listOf(0.18f, 0.44f, 0.70f).forEach { phase ->
                val j = poseAt(motion, phase)
                sig += j.frontHandX + j.frontHandY * 1.7f + j.backHandX * 0.6f +
                    j.weaponTipY * 0.3f + j.frontKneeX * 0.4f
            }
            sig.toInt()
        }
        val unique = signatures.values.toSet().size
        println("[TEST] 새 모션 자세 ${motions.size}개 중 서로 다른 값 $unique")
        if (unique < motions.size) {
            val same = signatures.entries.groupBy { it.value }.filter { it.value.size > 1 }
            println("[TEST] 같은 자세: " + same.values.joinToString { list -> list.joinToString(",") { it.key.label } })
        }
        assertTrue("새 모션 자세가 겹친다: $unique/${motions.size}", unique >= motions.size - 1)
    }

    @Test
    fun slamLiftsBothHandsThenDropsLowAndRaisesRubble() {
        val up = poseAt(SkillMotion.SLAM, 0.26f)
        val down = poseAt(SkillMotion.SLAM, 0.54f)
        println("[TEST] 내려찍기 들기 손=${up.frontHandY} 머리=${up.headY} 내리침 손=${down.frontHandY} 엉덩이=${down.hipY}")
        assertTrue("무기를 머리 위로 들지 않는다", up.frontHandY < up.headY)
        assertTrue("땅으로 내리찍지 않는다", down.frontHandY > down.shoulderY + 4f)
        assertTrue("내려찍을 때 몸이 낮아지지 않는다", down.hipY > up.hipY)
    }

    @Test
    fun leapSlamLeavesTheGroundBeforeLanding() {
        val air = poseAt(SkillMotion.LEAP_SLAM, 0.30f)
        val land = poseAt(SkillMotion.LEAP_SLAM, 0.78f)
        println("[TEST] 도약 떠오름=${air.hipY} 착지=${land.hipY}")
        assertTrue("도약하지 않는다", air.hipY < land.hipY - 8f)
    }

    @Test
    fun spearThrustPushesTheTipForward() {
        val ready = poseAt(SkillMotion.SPEAR_THRUST, 0.02f)
        val thrust = poseAt(SkillMotion.SPEAR_THRUST, 0.30f)
        println("[TEST] 창 찌르기 팔=${ready.frontHandX} → ${thrust.frontHandX} 창끝=${thrust.weaponTipX}")
        assertTrue("팔을 앞으로 내지르지 않는다", thrust.frontHandX > ready.frontHandX + 14f)
        assertTrue("창끝이 앞으로 가지 않는다", thrust.weaponTipX > thrust.shoulderX + 6f)
    }

    @Test
    fun cycloneTurnsTheBodyWhileAdvancing() {
        val spin = SkillPoses.bodySpin(SkillMotion.CYCLONE, attack = 0.4f)
        println("[TEST] 회오리바람 몸회전=$spin")
        assertTrue("회오리바람이 돌지 않는다: $spin", spin > 3.0f)
    }

    // ------------------------------------------------------------ 전투 동작

    @Test
    fun everyNewMotionCastsAndDealsDamage() {
        val cases = listOf(
            Triple("뼈 박살", SkillMotion.SLAM, SkillEffectType.MELEE),
            Triple("도약 강타", SkillMotion.LEAP_SLAM, SkillEffectType.MELEE),
            Triple("대지 가르기", SkillMotion.FISSURE, SkillEffectType.MELEE),
            Triple("도끼 베기", SkillMotion.CLEAVE, SkillEffectType.MELEE),
            Triple("단검 찌르기", SkillMotion.STAB, SkillEffectType.MELEE),
            Triple("창 찌르기", SkillMotion.SPEAR_THRUST, SkillEffectType.MELEE),
            Triple("창 투척", SkillMotion.SPEAR_THROW, SkillEffectType.MELEE),
            Triple("방패 돌진", SkillMotion.SHIELD_CHARGE, SkillEffectType.MELEE),
            Triple("육척봉 타격", SkillMotion.STAFF_SPIN, SkillEffectType.MELEE),
            Triple("도리깨 타격", SkillMotion.FLAIL_SWING, SkillEffectType.MELEE),
            Triple("주먹질", SkillMotion.PUNCH, SkillEffectType.MELEE),
            Triple("지진 함성", SkillMotion.WAR_CRY, SkillEffectType.MELEE),
            Triple("카루이 깃발", SkillMotion.BANNER, SkillEffectType.MELEE),
            Triple("화살비", SkillMotion.ARROW_RAIN, SkillEffectType.ICE),
            Triple("독 폭발 화살", SkillMotion.POISON_SHOT, SkillEffectType.CHAOS),
            Triple("석궁 사격", SkillMotion.CROSSBOW_SHOT, SkillEffectType.MELEE),
            Triple("연쇄 번개", SkillMotion.CHAIN_BOLT, SkillEffectType.LIGHTNING),
            Triple("서리 화살침", SkillMotion.FROST_BOLT, SkillEffectType.ICE),
            Triple("화염 벽", SkillMotion.FLAME_WALL, SkillEffectType.FIRE),
            Triple("소각", SkillMotion.CHANNEL_BEAM, SkillEffectType.FIRE),
            Triple("신성화", SkillMotion.GROUND_RUNE, SkillEffectType.FIRE),
            Triple("사술 폭발", SkillMotion.HEX_BURST, SkillEffectType.CHAOS),
            Triple("좀비 소환", SkillMotion.SUMMON, SkillEffectType.MINION),
            Triple("루잔의 선고", SkillMotion.COMMAND, SkillEffectType.MELEE),
            Triple("단련", SkillMotion.AURA_PULSE, SkillEffectType.MELEE),
            Triple("화염 덫", SkillMotion.TRAP, SkillEffectType.FIRE),
            Triple("칼날 소용돌이", SkillMotion.BLADE_VORTEX, SkillEffectType.MELEE),
            Triple("영체 단검", SkillMotion.ETHEREAL_KNIVES, SkillEffectType.MELEE),
            Triple("회오리바람", SkillMotion.CYCLONE, SkillEffectType.MELEE),
            Triple("그림자 습격", SkillMotion.STAB, SkillEffectType.MELEE),
            Triple("어둠의 망토", SkillMotion.DARKNESS, SkillEffectType.CHAOS),
            Triple("고르의 성약", SkillMotion.SUMMON, SkillEffectType.CHAOS),
            Triple("가르는 바람", SkillMotion.WIND_BLADE, SkillEffectType.MELEE),
            Triple("부정한 의식", SkillMotion.GROUND_RUNE, SkillEffectType.CHAOS),
            Triple("연막", SkillMotion.SHADOW_DASH, SkillEffectType.CHAOS),
            Triple("쇠의 비", SkillMotion.ARROW_RAIN, SkillEffectType.MELEE),
        )
        cases.forEach { (name, motion, fx) ->
            assertEquals(name, motion, SkillMotions.detect(name))
            val world = world(name, fx)
            repeat(60 * 3) { world.update(1.0 / 60.0) }
            println("[TEST] $name → ${motion.label} 피해=${world.damageDealt.toLong()} 이펙트=${world.effects.size}")
            assertTrue("$name 이 공격하지 않았다", world.player.attackCount > 0)
            // 버프·저주·징표는 직접 피해를 주지 않는다 — 디버프와 연출만 남긴다.
            val form = SkillProfiles.ofNames(name).form
            if (form != SkillForm.SELF_BUFF && form != SkillForm.CURSE && form != SkillForm.MARK &&
                form != SkillForm.DARKNESS && form != SkillForm.AURA && form != SkillForm.BANNER
            ) {
                assertTrue("$name 이 피해를 주지 않았다", world.damageDealt > 0.0)
            }
            assertTrue("$name 이 아무 이펙트도 남기지 않았다", world.effects.isNotEmpty() || world.projectiles.isNotEmpty())
        }
    }

    @Test
    fun trapArmsThenBlowsUpLater() {
        val world = world("Fire Trap", SkillEffectType.FIRE)
        // 첫 시전이 끝난 직후에는 아직 터지지 않았다
        repeat(30) { world.update(1.0 / 60.0) }
        val early = world.damageDealt
        repeat(90) { world.update(1.0 / 60.0) }
        println("[TEST] 덫 설치 직후 피해=$early → 1.5초 뒤=${world.damageDealt.toLong()}")
        assertTrue("덫이 설치되자마자 터졌다", world.damageDealt > early)
        assertTrue("덫이 아무 피해도 주지 않았다", world.damageDealt > 0.0)
    }

    @Test
    fun bannerKeepsPulsingAfterItIsPlanted() {
        val world = world("Karui Standard", SkillEffectType.MELEE)
        repeat(60) { world.update(1.0 / 60.0) }
        val afterPlant = world.damageDealt
        repeat(60 * 5) { world.update(1.0 / 60.0) }
        println("[TEST] 깃발 설치 후=${afterPlant.toLong()} 5초 뒤=${world.damageDealt.toLong()}")
        assertTrue("깃발이 설치 뒤에도 계속 때리지 않는다", world.damageDealt > afterPlant)
    }

    @Test
    fun summonCallsACompanionOntoTheField() {
        val world = world("Raise Zombie", SkillEffectType.MINION)
        repeat(60 * 2) { world.update(1.0 / 60.0) }
        println("[TEST] 소환수 ${world.minions.size}마리 ${world.minions.map { it.label }}")
        assertTrue("소환수가 세워지지 않았다", world.minions.any { it.alive })
    }

    @Test
    fun bladeVortexBuildsUpBladesAroundThePlayer() {
        val world = world("Blade Vortex", SkillEffectType.MELEE)
        var most = 0
        repeat(60 * 4) {
            world.update(1.0 / 60.0)
            most = maxOf(most, world.player.bladeStacks)
        }
        println("[TEST] 칼날 겹침=$most 피해=${world.damageDealt.toLong()}")
        assertTrue("칼날이 쌓이지 않는다", most >= 2)
    }

    @Test
    fun darknessAndShadowDashPutThePlayerIntoStealth() {
        val dark = world("Cloak of Darkness", SkillEffectType.CHAOS)
        repeat(60) { dark.update(1.0 / 60.0) }
        println("[TEST] 어둠 은신=${dark.player.stealthT}")
        assertTrue("어둠이 은신을 걸지 않는다", dark.player.stealthT > 0f)

        val dash = world("Shroud", SkillEffectType.MELEE)
        repeat(30) { dash.update(1.0 / 60.0) }
        println("[TEST] 그림자 질주 은신=${dash.player.stealthT} 잔상=${dash.effects.count { it.kind == FxKind.AFTERIMAGE }}")
        assertTrue("그림자 질주가 은신을 남기지 않는다", dash.player.stealthT > 0f)
    }

    @Test
    fun plantSupportBloomsThePoisonArrow() {
        val plain = world("Poisonburst Arrow", SkillEffectType.CHAOS)
        val bloom = world("Poisonburst Arrow", SkillEffectType.CHAOS, plantBloom = true)
        var plainPetals = 0
        var bloomPetals = 0
        repeat(60 * 2) {
            plain.update(1.0 / 60.0)
            bloom.update(1.0 / 60.0)
            plainPetals = maxOf(plainPetals, plain.effects.count { fx -> fx.kind == FxKind.CRYSTAL })
            bloomPetals = maxOf(bloomPetals, bloom.effects.count { fx -> fx.kind == FxKind.CRYSTAL })
        }
        println("[TEST] 재빠른 성장 없음 피해=${plain.damageDealt.toLong()} 꽃=$plainPetals / 있음=${bloom.damageDealt.toLong()} 꽃=$bloomPetals")
        assertTrue("재빠른 성장이 꽃을 피우지 않는다", plainPetals == 0 && bloomPetals > 0)
    }

    @Test
    fun cycloneMovesTowardTheEnemyWhileSpinning() {
        val world = world("Cyclone", SkillEffectType.MELEE)
        val startX = world.player.x
        val startY = world.player.y
        var travelled = 0.0
        var lastX = startX
        var lastY = startY
        repeat(120) {
            world.update(1.0 * 60.0 / 3600.0)
            travelled += hypot(world.player.x - lastX, world.player.y - lastY)
            lastX = world.player.x
            lastY = world.player.y
        }
        println("[TEST] 회오리바람 이동=${travelled.toInt()}px 회전=${world.player.whirlTimer}")
        assertTrue("회오리바람이 앞으로 나아가지 않는다", travelled > 10.0)
        assertNotEquals("회전 시간이 잡히지 않았다", 0f, abs(world.player.whirlTimer))
    }
}
