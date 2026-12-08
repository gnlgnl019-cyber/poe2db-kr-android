package com.sunuhwi.poe2dbkr

/**
 * 카탈로그의 스킬 젬 하나로 모션 미리보기를 세운다.
 *
 * 전투 시뮬레이터(BattleWorld)를 그대로 쓰되 허수아비 하나만 세운 연습장으로 돌린다.
 * 여기서 정하는 수치는 화면에 뜨는 피해 숫자와 공격 속도 정도이고, 보는 사람이
 * 확인할 것은 스킬의 동작이므로 무기·공격 형태·이펙트를 모션에 맞춰 고른다.
 */
object SkillPreview {

    /** 미리보기 기준 DPS — 피해 숫자의 크기만 정한다 */
    private const val DPS = 12_000.0

    /** 스킬 이름으로 모션을 고른다 (poe2db 한글 이름과 영문 이름을 함께 넘긴다) */
    fun motionOf(item: CatalogItem): SkillMotion =
        SkillMotions.detect(item.nameEn, item.name)

    /** 스킬 이름과 태그로 이펙트 계열을 고른다 */
    fun effectOf(item: CatalogItem): SkillEffectType =
        SkillEffects.detect(item.nameEn, item.name, item.tags.joinToString(" "))

    /**
     * 손에 들 무기.
     *
     * 모션이 먼저 정하게 두는 이유는, 이름만 보고 고른 무기가 동작과 어긋나면
     * (예: 쇠뇌 연사 모션에 검) 그림이 엉뚱해지기 때문이다.
     */
    fun weaponOf(motion: SkillMotion, fx: SkillEffectType, item: CatalogItem): WeaponVisualType =
        when (motion) {
            SkillMotion.LIGHTNING_ARROW, SkillMotion.ICE_SHOT, SkillMotion.TORNADO_SHOT,
            SkillMotion.BARRAGE, SkillMotion.ARROW_RAIN, SkillMotion.POISON_SHOT,
            -> WeaponVisualType.BOW

            SkillMotion.CROSSBOW_VOLLEY, SkillMotion.GRENADE, SkillMotion.OIL_GRENADE,
            SkillMotion.OIL_BARRAGE,
            -> WeaponVisualType.CROSSBOW

            SkillMotion.SPEAR_THRUST, SkillMotion.SPEAR_THROW -> WeaponVisualType.SPEAR

            SkillMotion.WHIRLING_ASSAULT, SkillMotion.TWISTER, SkillMotion.TEMPEST_BELL,
            SkillMotion.STAFF_SPIN, SkillMotion.CYCLONE,
            -> WeaponVisualType.QUARTERSTAFF

            SkillMotion.SLAM, SkillMotion.LEAP_SLAM, SkillMotion.WAR_CRY -> WeaponVisualType.MACE
            SkillMotion.CLEAVE -> WeaponVisualType.AXE
            SkillMotion.FISSURE, SkillMotion.WHIRLING_SLASH, SkillMotion.WIND_BLADE -> WeaponVisualType.SWORD
            SkillMotion.STAB, SkillMotion.FLICKER, SkillMotion.SHADOW_DASH, SkillMotion.TRAP ->
                WeaponVisualType.DAGGER

            SkillMotion.FLAIL_SWING -> WeaponVisualType.FLAIL
            SkillMotion.SHIELD_CHARGE -> WeaponVisualType.SHIELD

            SkillMotion.PUNCH, SkillMotion.KILLING_PALM, SkillMotion.BEAST_MAUL,
            SkillMotion.BEAST_HOWL, SkillMotion.WYVERN_BREATH, SkillMotion.AURA_PULSE,
            SkillMotion.BANNER, SkillMotion.DARKNESS, SkillMotion.COMMAND,
            -> WeaponVisualType.NONE

            // 날아가는 주문은 완드, 크게 그리는 주문은 지팡이를 쥔다.
            SkillMotion.SPARK, SkillMotion.FIREBALL, SkillMotion.CHAIN_BOLT,
            SkillMotion.FROST_BOLT, SkillMotion.HEX_BURST, SkillMotion.CURSE,
            SkillMotion.ETHEREAL_KNIVES, SkillMotion.CHANNEL_BEAM,
            -> WeaponVisualType.WAND

            SkillMotion.COMET, SkillMotion.HOLY_BURST, SkillMotion.ICE_NOVA,
            SkillMotion.FROST_BOMB, SkillMotion.SPIRIT_GUST, SkillMotion.SUMMON,
            SkillMotion.TOTEM, SkillMotion.FLAME_WALL, SkillMotion.BLADE_VORTEX,
            SkillMotion.COVENANT,
            -> WeaponVisualType.STAFF

            // 따로 잡아 둔 모션이 없는 스킬 — 태그와 이펙트로 가른다.
            SkillMotion.DEFAULT -> when {
                item.tags.any { it.contains("주문") } -> WeaponVisualType.WAND
                fx == SkillEffectType.MELEE -> WeaponVisualType.SWORD
                else -> WeaponTypes.fallbackFor(fx)
            }
        }

    /** 무기에 맞는 공격 형태 (맨손 타격은 맨손으로) */
    fun formOf(motion: SkillMotion, weapon: WeaponVisualType, fx: SkillEffectType): AttackForm =
        when {
            motion == SkillMotion.PUNCH || motion == SkillMotion.KILLING_PALM -> AttackForm.UNARMED
            weapon == WeaponVisualType.NONE -> WeaponTypes.attackForm(weapon, fx)
            else -> weapon.form
        }

    /** 미리보기 공격 속도 — 동작이 큰 근접기·주문은 조금 느리게, 연타 계열은 빠르게 */
    private fun apsOf(form: AttackForm): Double = when (form) {
        AttackForm.MELEE -> 1.35
        AttackForm.BOW -> 1.5
        AttackForm.CROSSBOW -> 1.4
        AttackForm.CAST -> 1.25
        AttackForm.UNARMED -> 1.6
    }

    /** 카탈로그 항목 하나로 연습장 수치를 만든다 */
    fun statsOf(item: CatalogItem): BattlePlayerStats {
        val motion = motionOf(item)
        val fx = effectOf(item)
        val weapon = weaponOf(motion, fx, item)
        val form = formOf(motion, weapon, fx)
        val name = item.nameEn.ifBlank { item.name }
        return BattlePlayerStats(
            className = "",
            skillName = name,
            fx = fx,
            weapon = weapon,
            form = form,
            dps = DPS,
            aps = apsOf(form),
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
        )
    }

    /** 연습장 전투 — 허수아비 하나만 서고 끝나지 않는다 */
    fun world(item: CatalogItem, seed: Long = System.nanoTime()): BattleWorld =
        BattleWorld(
            stats = statsOf(item),
            mode = BattleMode.MAP,
            mobCount = 1,
            amp = false,
            boss = null,
            seed = seed,
            preview = true,
        ).apply {
            // 허수아비 가까이에서 시작해 창을 열자마자 시전이 보이게 한다 (걸어가는 시간을 줄인다).
            player.x = 320f
            player.y = 400f
        }
}
