package com.sunuhwi.poe2dbkr

/**
 * 카탈로그의 스킬 젬 하나로 모션 미리보기를 세운다.
 *
 * 전투 시뮬레이터(BattleWorld)를 그대로 쓰되 허수아비 하나만 세운 연습장으로 돌린다.
 * 여기서 정하는 수치는 화면에 뜨는 피해 숫자와 공격 속도 정도이고, 보는 사람이
 * 확인할 것은 스킬의 동작이므로 무기·공격 형태·이펙트를 [SkillProfiles]가 고른
 * 동작에 맞춰 세운다.
 *
 * 소환 스킬이면 그 젬이 소환하는 소환수만 세우고, 소환수가 젬 설명대로
 * 활을 쏘고·폭탄을 던지고·원소 탄환을 날리고·아군을 고치는 모습을 보여 준다.
 */
object SkillPreview {

    /** 미리보기 기준 DPS — 피해 숫자의 크기만 정한다 */
    private const val DPS = 12_000.0

    /** 이 스킬의 인게임 동작 (속성·형태·무기·소환수) */
    fun profileOf(item: CatalogItem): SkillProfile = SkillProfiles.of(item)

    /** 스킬 이름으로 모션을 고른다 */
    fun motionOf(item: CatalogItem): SkillMotion = profileOf(item).motion

    /** 이펙트 계열 — 속성에서 바로 나온다 */
    fun effectOf(item: CatalogItem): SkillEffectType = profileOf(item).element.fx

    /** 손에 들 무기 */
    fun weaponOf(profile: SkillProfile): WeaponVisualType = profile.weapon

    /**
     * 무기와 모션으로 정한 손에 들 무기.
     * (같은 모션을 여러 무기로 쓰는 스킬이 있어 프로필의 무기를 먼저 본다)
     */
    fun weaponOf(motion: SkillMotion, fx: SkillEffectType, item: CatalogItem): WeaponVisualType {
        val profile = profileOf(item)
        if (profile.weapon != WeaponVisualType.NONE) return profile.weapon
        // 프로필이 맨손인데 모션이 무기를 요구하면 모션 쪽을 따른다.
        return when (motion) {
            SkillMotion.SLAM, SkillMotion.LEAP_SLAM, SkillMotion.FISSURE -> WeaponVisualType.MACE
            SkillMotion.CLEAVE -> WeaponVisualType.AXE
            SkillMotion.STAB, SkillMotion.FLICKER -> WeaponVisualType.DAGGER
            SkillMotion.SPEAR_THRUST, SkillMotion.SPEAR_THROW -> WeaponVisualType.SPEAR
            SkillMotion.STAFF_SPIN, SkillMotion.CYCLONE, SkillMotion.WHIRLING_ASSAULT -> WeaponVisualType.QUARTERSTAFF
            SkillMotion.FLAIL_SWING -> WeaponVisualType.FLAIL
            SkillMotion.SHIELD_CHARGE -> WeaponVisualType.SHIELD
            SkillMotion.LIGHTNING_ARROW, SkillMotion.ICE_SHOT, SkillMotion.TORNADO_SHOT,
            SkillMotion.BARRAGE, SkillMotion.ARROW_RAIN, SkillMotion.POISON_SHOT -> WeaponVisualType.BOW
            SkillMotion.CROSSBOW_VOLLEY, SkillMotion.GRENADE, SkillMotion.OIL_GRENADE,
            SkillMotion.OIL_BARRAGE, SkillMotion.CROSSBOW_SHOT -> WeaponVisualType.CROSSBOW
            SkillMotion.SNIPE, SkillMotion.DETONATING_ARROW -> WeaponVisualType.BOW
            SkillMotion.ARMOUR_BREAK, SkillMotion.PERFECT_STRIKE -> WeaponVisualType.MACE
            SkillMotion.PUNCH, SkillMotion.KILLING_PALM -> WeaponVisualType.NONE
            else -> WeaponVisualType.STAFF
        }
    }

    /**
     * 무기에 맞는 공격 형태.
     * 소환·저주·버프처럼 무기를 안 드는 마법은 주문(CAST), 맨손 타격은 맨손으로 친다.
     */
    fun formOf(profile: SkillProfile): AttackForm {
        val form = profile.form
        if (form == SkillForm.UNARMED) return AttackForm.UNARMED
        return when (profile.weapon) {
            WeaponVisualType.BOW -> AttackForm.BOW
            WeaponVisualType.CROSSBOW -> AttackForm.CROSSBOW
            WeaponVisualType.STAFF, WeaponVisualType.WAND, WeaponVisualType.SCEPTRE -> AttackForm.CAST
            WeaponVisualType.NONE -> when (form) {
                SkillForm.STRIKE, SkillForm.MULTI_STRIKE, SkillForm.STAB, SkillForm.CLEAVE,
                SkillForm.SLAM, SkillForm.LEAP_SLAM, SkillForm.FISSURE, SkillForm.WHIRL,
                SkillForm.WHIRLING_ASSAULT, SkillForm.WHIRL_SLASH, SkillForm.BELL, SkillForm.SHIELD,
                SkillForm.DASH_STRIKE, SkillForm.FLICKER, SkillForm.DASH, SkillForm.WIND,
                SkillForm.KNIVES, SkillForm.BLADE_VORTEX, SkillForm.BEAR, SkillForm.WOLF,
                SkillForm.WYVERN, SkillForm.OIL -> AttackForm.MELEE
                // 저주·소환·주문처럼 무기를 안 드는 마법은 주문(CAST)으로 시전한다.
                else -> AttackForm.CAST
            }
            WeaponVisualType.QUARTERSTAFF, WeaponVisualType.SPEAR, WeaponVisualType.SWORD,
            WeaponVisualType.AXE, WeaponVisualType.MACE, WeaponVisualType.DAGGER,
            WeaponVisualType.CLAW, WeaponVisualType.FLAIL, WeaponVisualType.SHIELD -> AttackForm.MELEE
        }
    }

    /** 무기·모션으로 공격 형태를 고르는 옛 경로 (테스트·다른 화면 호환) */
    fun formOf(motion: SkillMotion, weapon: WeaponVisualType, fx: SkillEffectType): AttackForm =
        when {
            motion == SkillMotion.PUNCH || motion == SkillMotion.KILLING_PALM -> AttackForm.UNARMED
            weapon == WeaponVisualType.NONE -> WeaponTypes.attackForm(weapon, fx)
            else -> weapon.form
        }

    /** 미리보기 공격 속도 — 동작이 큰 근접기·주문은 조금 느리게, 연타 계열은 빠르게 */
    private fun apsOf(form: AttackForm, motion: SkillMotion): Double = when {
        motion == SkillMotion.PUNCH || motion == SkillMotion.STAB || motion == SkillMotion.STAFF_SPIN -> 2.0
        motion == SkillMotion.BARRAGE || motion == SkillMotion.CROSSBOW_VOLLEY -> 1.7
        form == AttackForm.MELEE -> 1.35
        form == AttackForm.BOW -> 1.5
        form == AttackForm.CROSSBOW -> 1.4
        form == AttackForm.CAST -> 1.25
        else -> 1.6
    }

    /** 카탈로그 항목 하나로 연습장 수치를 만든다 */
    fun statsOf(item: CatalogItem): BattlePlayerStats {
        val profile = profileOf(item)
        val motion = profile.motion
        val fx = profile.element.fx
        val weapon = profile.weapon
        val form = formOf(profile)
        val name = item.nameEn.ifBlank { item.name }
        return BattlePlayerStats(
            className = "",
            skillName = name,
            fx = fx,
            weapon = weapon,
            form = form,
            dps = DPS,
            aps = apsOf(form, motion),
            critChance = 25.0,
            critMulti = 220.0,
            life = 3_200.0,
            es = 400.0,
            physRed = 32.0,
            evade = 18.0,
            fireRes = 75.0,
            coldRes = 75.0,
            lightRes = 75.0,
            chaosRes = 0.0,
            ehp = 26_000.0,
            dpsBase = DPS,
            motion = motion,
            // 형태 변환 스킬은 미리보기에서도 그 야수(곰·늑대인간·와이번)로 변신해 싸운다.
            beast = profile.beastForm,
            minions = minionPlanOf(profile, item),
        )
    }

    /**
     * 소환 스킬 미리보기의 소환 구성.
     *
     * 그 젬이 부르는 소환수만 세운다. 성직자처럼 혼자서는 하는 일이 보이지 않는
     * 소환수는 해골 전사를 곁들여 치료·부활하는 모습을 보여 준다.
     */
    fun minionPlanOf(profile: SkillProfile, item: CatalogItem): MinionPlan {
        if (profile.form != SkillForm.MINION) return MinionPlan.EMPTY
        val type = Minions.previewType(profile.minionKey, item.nameEn, item.name) ?: return MinionPlan.EMPTY
        val spawns = ArrayList<MinionSpawn>()
        spawns.add(MinionSpawn(type, previewCount(type)))
        when (type.attack) {
            MinionAttack.HEAL -> {
                // 성직자는 고칠 대상이 있어야 한다 — 해골 전사를 곁들인다.
                Minions.previewType("skeletal warrior")?.let { spawns.add(MinionSpawn(it, 2)) }
            }
            MinionAttack.NONE -> Unit
            else -> Unit
        }
        // 미리보기 DPS를 소환수 몫으로 나눈다 (합이 1이 되게 맞춘 뒤 화면 DPS를 곱한다).
        val total = spawns.sumOf { it.type.dpsShare * it.count }
        if (total <= 0.0001) {
            // 두꺼비처럼 스스로 피해를 안 적는 소환수는 화면 DPS를 그대로 나눠 갖는다.
            val share = DPS * 0.75 / spawns.sumOf { it.count }.coerceAtLeast(1)
            return MinionPlan(
                spawns = spawns.map { spawn -> MinionSpawn(spawn.type.copy(dpsShare = share), spawn.count) },
                spiritBudget = 100.0,
            )
        }
        val scale = DPS * 0.75 / total
        return MinionPlan(
            spawns = spawns.map { spawn -> MinionSpawn(spawn.type.copy(dpsShare = spawn.type.dpsShare * scale), spawn.count) },
            spiritBudget = 100.0,
        )
    }

    private fun previewCount(type: MinionType): Int = when (type.attack) {
        MinionAttack.HEAL, MinionAttack.BOMB -> 2
        MinionAttack.BOW, MinionAttack.FIRE_BOLT, MinionAttack.COLD_BOLT,
        MinionAttack.LIGHTNING_BOLT, MinionAttack.CHAOS_BOLT -> 2
        else -> type.count.coerceIn(1, 4)
    }

    /** 연습장 전투 — 허수아비 하나만 서고 끝나지 않는다 */
    fun world(item: CatalogItem, seed: Long = System.nanoTime()): BattleWorld {
        val stats = statsOf(item)
        return BattleWorld(
            stats = stats,
            mode = BattleMode.MAP,
            mobCount = 1,
            amp = false,
            boss = null,
            seed = seed,
            preview = true,
        ).apply {
            // 허수아비 가까이에서 시작해 창을 열자마자 시전이 보이게 한다 (걸어가는 시간을 줄인다).
            // 소환수가 있으면 왼쪽에 자리를 비워 소환수와 허수아비가 한 화면에 들어오게 한다.
            val startX = if (stats.minions.isEmpty) 320f else 250f
            val shift = startX - player.x
            player.x = startX
            player.y = 400f
            // 소환수는 이미 플레이어 주위에 서 있다 — 같이 옮겨 화면 안에 들어오게 한다.
            for (m in minions) {
                m.x = (m.x + shift).coerceIn(30f, 760f)
                m.y = m.y.coerceIn(90f, 620f)
            }
        }
    }
}
