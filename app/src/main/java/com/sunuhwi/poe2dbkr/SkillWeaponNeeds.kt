package com.sunuhwi.poe2dbkr

/**
 * 스킬 하나가 인게임에서 쓸 수 있는 무기.
 *
 * [SkillProfile.weapon] 은 손에 드는 무기(연출)라서 주문은 지팡이를, 버프는 맨손을 든다.
 * 이 표는 그것과 별개로 "이 무기를 들고 이 스킬을 실제로 쓸 수 있는가"만 적는다.
 *  - 주문·소환·버프·함성·징표·덫·형태 변환(부적)은 어떤 무기를 들어도 쓴다.
 *  - 활·쇠뇌·창·육척봉·단검 같은 공격 스킬은 그 무기군에서만 나간다.
 *
 * 값은 선우휘님이 준 스킬 461종 표(`app/src/test/resources/skill-gems-461.tsv`)의 `사용 무기` 열에서
 * `scripts/apply_weapon_needs.py` 가 그대로 옮긴다. 손 개수가 적힌 줄(한손 철퇴·양손 철퇴·양손 검)은
 * 그대로 지키고, 기본 공격 세 개(철퇴 타격·검 베기·도끼 베기)만 poe2db 가 같은 이름으로
 * 한손·양손 변형을 따로 두고 있어서 어느 쪽 무기로도 쓰게 둔다.
 *
 * 무기를 아직 고르지 않은 상태(맨손)는 이 표로 막지 않는다 — [SkillLab.blockReason] 참고.
 */
enum class Handedness { ANY, ONE, TWO }

/** 스킬이 요구하는 무기 한 갈래 — 종류와 손 개수 */
data class WeaponRule(
    val type: WeaponVisualType,
    val hands: Handedness = Handedness.ANY,
) {
    /** 화면에 쓰는 이름 — "활", "양손 철퇴", "맨손" */
    val label: String
        get() = when (type) {
            WeaponVisualType.NONE -> "맨손"
            WeaponVisualType.WAND -> "마법봉"
            WeaponVisualType.SCEPTRE -> "셉터"
            WeaponVisualType.SHIELD -> "방패"
            else -> when (hands) {
                Handedness.ANY -> type.label
                Handedness.ONE -> "한손 ${type.label}"
                Handedness.TWO -> "양손 ${type.label}"
            }
        }

    /** 이 무기로 이 갈래를 채우는지 */
    fun matches(weapon: WeaponVisualType, twoHanded: Boolean): Boolean {
        // 방패는 보조 손에 드는 물건이라 한손 무기와 함께 쓴다 (이 앱은 무기를 하나만 들지만 인게임은 같이 든다).
        if (type == WeaponVisualType.SHIELD && weapon != WeaponVisualType.SHIELD) return !twoHanded
        if (type != weapon) return false
        return when (hands) {
            Handedness.ANY -> true
            Handedness.ONE -> !twoHanded
            Handedness.TWO -> twoHanded
        }
    }
}

/** 스킬 하나가 요구하는 무기 — 여러 갈래면 그중 하나를 들면 된다 */
data class SkillWeaponNeed(val rules: List<WeaponRule>) {

    /** 무기를 가리지 않는다 (맨손 포함) */
    val unrestricted: Boolean get() = rules.isEmpty()

    fun allows(weapon: WeaponVisualType, twoHanded: Boolean): Boolean =
        rules.isEmpty() || rules.any { it.matches(weapon, twoHanded) }

    /** 사유에 쓰는 이름 — "활", "양손 철퇴", "활·창", "무기 무관" */
    val label: String
        get() = if (rules.isEmpty()) "무기 무관" else rules.joinToString("·") { it.label }
}

/**
 * 스킬 이름 → 요구 무기.
 *
 * 이름은 카탈로그의 영문 이름으로 찾는다 (한글 이름은 번역이 바뀌면 흔들린다).
 * 표에 없는 새 스킬은 [SkillWeaponNeed.unrestricted] 로 두어 막지 않는다.
 */
object SkillWeaponNeeds {

    /** 무기를 가리지 않는다 — 맨손으로도 쓴다 */
    val UNRESTRICTED = SkillWeaponNeed(emptyList())

    private fun need(vararg rules: WeaponRule): SkillWeaponNeed = SkillWeaponNeed(rules.toList())

    // BEGIN NEEDS — scripts/apply_weapon_needs.py 가 다시 쓴다
    private val GROUPS: List<Pair<SkillWeaponNeed, List<String>>> = listOf(
        // 무기를 가리지 않는다 — 주문·소환·버프·함성·징표·덫·형태 변환(부적)·발동 (295종)
        UNRESTRICTED to listOf(
            "Abyssal Pact", "Alchemist's Boon", "Align Fate", "Ancestral Cry", "Ancestral Spirits",
            "Animus Exchange", "Animus Splinters", "Apocalypse", "Arc", "Arcane Parry", "Archmage",
            "Archon of Chayula", "Arctic Armour", "Arctic Howl", "Attrition", "Azmerian Swarms",
            "Azmerian Wolf", "Ball Lightning", "Barkskin", "Barrier Invocation", "Berserk", "Bind Spectre",
            "Bitter Dead", "Black Powder Blitz", "Blasphemy", "Blink", "Blood Boil", "Blood Rage",
            "Bloodhound's Mark", "Bone Blast", "Bone Cage", "Bone Offering", "Bonestorm", "Briarpatch",
            "Bursting Fen Toad", "Cackling Companions", "Called Shots", "Cast on Block",
            "Cast on Charm Use", "Cast on Critical", "Cast on Dodge", "Cast on Elemental Ailment",
            "Cast on Minion Death", "Chaos Bolt", "Chaotic Surge", "Charge Regulation",
            "Cloak of Darkness", "Cluster Trap", "Coiling Bolts", "Combat Frenzy", "Comet",
            "Concussive Trap", "Conductive Runes", "Consecrate", "Contagion", "Convalescence",
            "Covenant of Beidat", "Covenant of Ghorr", "Covenant of K'Tash", "Cross Slash", "Dark Effigy",
            "Dark Pact", "Dart Traps", "Decompose", "Defiance Banner", "Demon Form", "Demon Magus",
            "Despair", "Detonate", "Detonate Dead", "Detonate Living", "Devour", "Discipline",
            "Dread Banner", "Eclipse", "Electrocution Trap", "Elemental Conflux", "Elemental Expression",
            "Elemental Invocation", "Elemental Storm", "Elemental Surge", "Elemental Weakness",
            "Ember Fusillade", "Encase in Jade", "Enervating Nova", "Enfeeble", "Engulf in Darkness",
            "Entangle", "Essence Drain", "Eternal March", "Eternal Rage", "Explosive Transmutation",
            "Exsanguinate", "Eye of Winter", "Ezomyte Standard", "Feast of Flesh", "Feral Invocation",
            "Ferocious Roar", "Fire Spell on Hit", "Fire Trap", "Fireball", "Firebolt", "Firestorm",
            "Flame Breath", "Flame Wall", "Flameblast", "Fragments Of The Past", "Freezing Mark",
            "Freezing Shards", "Freezing Trap", "Frost Bomb", "Frost Darts", "Frost Wall", "Frostbolt",
            "Frostflame Nova", "Fulmination", "Furious Slam", "Fury of the Mountain", "Future-Past",
            "Galvanic Field", "Gemini Surge", "Ghost Dance", "Grim Bargain", "Grim Feast", "Grim Pillars",
            "Guillotine", "Harbinger of Madness", "Heart of Ice", "Herald of Ash", "Herald of Blood",
            "Herald of Ice", "Herald of Plague", "Herald of Thunder", "Herald of the Royal Queen",
            "Hexblast", "Hollow Focus", "Hollow Form", "Hollow Resonance", "Hollow Shell",
            "Honourbound Blade", "Ice Nova", "Icestorm", "Impurity", "Incinerate", "Inevitable Agony",
            "Infernal Cry", "Intimidate", "Into the Breach", "Iron Ward", "Karui Standard",
            "Kelari's Deception", "Kelari's Judgment", "Kelari's Malediction", "Kelari, the Tainted Sands",
            "Leylines", "Liberator's Chariot", "Life Remnants", "Lightning Bolt", "Lightning Conduit",
            "Lightning Warp", "Lingering Illusion", "Living Bomb", "Lunar Assault", "Lunar Blessing",
            "Malice", "Mana Drain", "Mana Remnants", "Mana Tempest", "Manifest Weapon",
            "Maraketh Standard", "Maul", "Meditate", "Midnight Zenith", "Mirror of Refraction",
            "Mist Raven", "Molten Crash", "Molten Shower", "Moment of Vulnerability",
            "Navira's Fracturing", "Navira's Oasis", "Navira's Well", "Navira, the Last Mirage",
            "Null Trap", "Oil Barrage", "Orb of Storms", "Overwhelming Presence", "Pain Offering",
            "Pinnacle of Power", "Plague Bearer", "Poison Trap", "Pounce", "Power Siphon",
            "Powered by Verisium", "Primal Bounty", "Profane Ritual", "Purity of Fire", "Purity of Ice",
            "Purity of Lightning", "Pyromantic Pact", "Queen's Procession", "Raging Spirits",
            "Rain of Blades", "Raise Zombie", "Rampage", "Ravenous Swarm", "Reap", "Reaper's Invocation",
            "Refutation", "Remnants of Kalguur", "Rend", "Repulsion", "Rite of Restoration",
            "Ritual Sacrifice", "Rolling Magma", "Runic Reprieve", "Runic Tempering", "Ruzhan's Fury",
            "Ruzhan's Reckoning", "Ruzhan's Trap", "Ruzhan, the Blazing Sword", "Sacrifice",
            "Sanguine Revelry", "Savage Fury", "Scapegoat", "Scavenged Plating", "Scrap Collector",
            "Seismic Cry", "Shockwave Totem", "Shrapnel Trap", "Shred", "Sigil of Power",
            "Siphon Elements", "Skeletal Arsonist", "Skeletal Brute", "Skeletal Cleric",
            "Skeletal Frost Mage", "Skeletal Reaver", "Skeletal Sniper", "Skeletal Storm Mage",
            "Skeletal Warrior", "Skyfall", "Snap", "Sniper's Mark", "Solar Orb", "Sorcery Ward",
            "Soul Extraction", "Soul Offering", "Soulrend", "Spark", "Spell Totem", "Spellslinger",
            "Spiraling Conspiracy", "Spirit Vessel", "Summon Infernal Hound", "Summon Squire",
            "Supporting Fire", "Tame Beast", "Temper Weapon", "Temporal Chains", "Temporal Rift",
            "Thrashing Vines", "Thundergod's Wrath", "Thunderstorm", "Time Freeze", "Time Snap",
            "Time of Need", "Tornado", "Trail of Caltrops", "Trinity", "Triskelion Cascade",
            "Unbound Avatar", "Unearth", "Unleash", "Untether", "Vaal Standard", "Valako's Charge",
            "Verisium Manifestations", "Virtuous Barrier", "Vivid Stampede", "Void Illusion",
            "Volatile Dead", "Volcano", "Voltaic Barrier", "Voltaic Mark", "Vulnerability",
            "Walking Calamity", "War Banner", "Wardbound Minions", "Wild Protector", "Wildwood's Gifts",
            "Wind Dancer", "Wing Blast", "Wither", "Withering Presence", "Wolf Pack"
        ),
        // 활 만 (20종)
        need(WeaponRule(WeaponVisualType.BOW)) to listOf(
            "Bow Shot", "Detonating Arrow", "Electrocuting Arrow", "Escape Shot", "Freezing Salvo",
            "Gas Arrow", "Ice Shot", "Lightning Arrow", "Lightning Rod", "Magnetic Salvo",
            "Phantasmal Arrow", "Poisonburst Arrow", "Rain of Arrows", "Shockchain Arrow", "Snipe",
            "Spiral Volley", "Stormcaller Arrow", "Tornado Shot", "Toxic Growth", "Vine Arrow"
        ),
        // 활·쇠뇌·창 만 (3종)
        need(WeaponRule(WeaponVisualType.BOW), WeaponRule(WeaponVisualType.CROSSBOW), WeaponRule(WeaponVisualType.SPEAR)) to listOf(
            "Mirage Archer", "Mirage Deadeye", "Toxic Domain"
        ),
        // 활·창 만 (3종)
        need(WeaponRule(WeaponVisualType.BOW), WeaponRule(WeaponVisualType.SPEAR)) to listOf(
            "Barrage", "Ice-Tipped Arrows", "Rhoa Mount"
        ),
        // 쇠뇌 만 (28종)
        need(WeaponRule(WeaponVisualType.CROSSBOW)) to listOf(
            "Armour Piercing Rounds", "Artillery Ballista", "Cluster Grenade", "Crossbow Shot",
            "Emergency Reload", "Explosive Grenade", "Explosive Shot", "Flash Grenade",
            "Fragmentation Rounds", "Galvanic Shards", "Gas Grenade", "Glacial Bolt", "Hailstorm Rounds",
            "High Velocity Rounds", "Ice Shards", "Incendiary Shot", "Mortar Cannon", "Oil Grenade",
            "Permafrost Bolts", "Plasma Blast", "Rapid Shot", "Requiem", "Shard Scavenger",
            "Shockburst Rounds", "Siege Ballista", "Siege Cascade", "Stormblast Bolts", "Voltaic Grenade"
        ),
        // 창 만 (23종)
        need(WeaponRule(WeaponVisualType.SPEAR)) to listOf(
            "Blood Hunt", "Cull The Weak", "Disengage", "Elemental Sundering", "Explosive Spear",
            "Fangs of Frost", "Glacial Lance", "Lightning Spear", "Primal Strikes", "Rake",
            "Rapid Assault", "Righteous Descent", "Shattering Spite", "Spear Stab", "Spear Throw",
            "Spear of Solaris", "Spearfield", "Storm Lance", "Thunderous Leap", "Twister",
            "Whirling Slash", "Whirlwind Lance", "Wind Serpent's Fury"
        ),
        // 육척봉 만 (22종)
        need(WeaponRule(WeaponVisualType.QUARTERSTAFF)) to listOf(
            "Charged Staff", "Crushing Fear", "Falling Thunder", "Flicker Strike", "Frozen Locus",
            "Gathering Storm", "Glacial Cascade", "Hand of Chayula", "Ice Strike", "Killing Palm",
            "Mantra of Destruction", "Quarterstaff Strike", "Shattering Palm", "Siphoning Strike",
            "Staggering Palm", "Storm Wave", "Tempest Bell", "Tempest Flurry", "Vaulting Impact",
            "Wave of Frost", "Whirling Assault", "Wind Blast"
        ),
        // 철퇴 만 (16종)
        need(WeaponRule(WeaponVisualType.MACE)) to listOf(
            "Ancestral Warrior Totem", "Armour Breaker", "Boneshatter", "Earthquake", "Earthshatter",
            "Forge Hammer", "Hammer of the Gods", "Leap Slam", "Mace Strike", "Molten Blast",
            "Molten Forge", "Perfect Strike", "Rolling Slam", "Stampede", "Sunder", "Volcanic Fissure"
        ),
        // 양손 철퇴 만 (2종)
        need(WeaponRule(WeaponVisualType.MACE, Handedness.TWO)) to listOf(
            "Starborn Onslaught", "Supercharged Slam"
        ),
        // 검 만 (14종)
        need(WeaponRule(WeaponVisualType.SWORD)) to listOf(
            "Blade Conduit", "Bloodied Blade", "Charged Slash", "Cyclone", "Earthrend", "Echoing Strikes",
            "Engage", "Haemorrhage", "Perforate", "Rain of Steel", "Rending Dash", "Sand Scour",
            "Slicing Winds", "Sword Slash"
        ),
        // 양손 검 만 (2종)
        need(WeaponRule(WeaponVisualType.SWORD, Handedness.TWO)) to listOf(
            "Blade Plunge", "Worldcutter"
        ),
        // 도끼 만 (1종)
        need(WeaponRule(WeaponVisualType.AXE)) to listOf(
            "Axe Slash"
        ),
        // 클로 만 (1종)
        need(WeaponRule(WeaponVisualType.CLAW)) to listOf(
            "Claw Stab"
        ),
        // 도리깨 만 (1종)
        need(WeaponRule(WeaponVisualType.FLAIL)) to listOf(
            "Flail Strike"
        ),
        // 단검 만 (13종)
        need(WeaponRule(WeaponVisualType.DAGGER)) to listOf(
            "Blade Vortex", "Blade of Night", "Contingency Plan", "Dagger Stab", "Ethereal Knives",
            "Nightmare", "Pestilent Volley", "Shadow Assault", "Shadow Extraction", "Shroud",
            "Viper Strike", "Whirling Blades", "Whispers of the Damned"
        ),
        // 단검·방패 만 (1종)
        need(WeaponRule(WeaponVisualType.DAGGER), WeaponRule(WeaponVisualType.SHIELD)) to listOf(
            "Duplicity"
        ),
        // 마법봉 만 (1종)
        need(WeaponRule(WeaponVisualType.WAND)) to listOf(
            "The Stars Answer"
        ),
        // 방패 만 (8종)
        need(WeaponRule(WeaponVisualType.SHIELD)) to listOf(
            "Fortifying Cry", "Magma Barrier", "Parry", "Raise Shield", "Resonating Shield",
            "Shield Charge", "Shield Wall", "Soaring Midnight"
        ),
        // 맨손 만 (7종)
        need(WeaponRule(WeaponVisualType.NONE)) to listOf(
            "Acidic Concoction", "Bleeding Concoction", "Crackling Palm", "Explosive Concoction",
            "Fulminating Concoction", "Punch", "Shattering Concoction"
        ),
        // 1.0에서 새로 들어온 스킬 — 주문·버프·징표·덫·소환·발동은 무기를 가리지 않는다
        UNRESTRICTED to listOf(
            "Accelerated Growth", "Assassin's Mark", "Blood Reservoir", "Bloodstalker",
            "Bone Shrapnel", "Burning Effigy", "Covenant of KTash", "Crater", "Crushing Earth",
            "Dominate", "Dreamer's Path", "Elemental Discharge", "Herald of Chayula",
            "Into The Shadows", "Jagged Edge", "Keeper of the Flame", "Projected Mirage",
            "Release Toxins", "Ruzhan's Gambit", "Sand Blink", "Shard of Winter",
            "Spirits of Solerai", "Transience", "Weaver's Trap"
        ),
        // 1.0 듀얼리스트 검 스킬
        need(WeaponRule(WeaponVisualType.SWORD)) to listOf(
            "Conduit", "Eviscerate", "Gladiator's Prowess", "Sandblast", "Seething Metal",
            "Shock and Awe", "Skewer"
        ),
        // 1.0 섀도우 단검 스킬
        need(WeaponRule(WeaponVisualType.DAGGER)) to listOf(
            "Cobra Lash", "Maligaros Extraction", "Viper's Bite"
        ),
        // 1.0 쇠뇌 탄약 스킬
        need(WeaponRule(WeaponVisualType.CROSSBOW)) to listOf(
            "Galvanic Rounds", "Shockburst Shards"
        ),
        // 1.0.0b~1.0.1에 추가된 스킬 — 주문·버프·징표·소환·발동은 무기를 가리지 않는다
        UNRESTRICTED to listOf(
            "Arctic Tomb", "Bastion of Light", "Beetle Swarm", "Blazing Glare", "Blessing of Lunaris", "Feasting Blade", "Blood Sacrifice", "Frostflame", "Bonespear Field", "Bunkerbuster", "Storm Caster", "Candlemaker's Incinerate", "Chayula's Grasp", "Curtain Call", "Dancing Mirages", "Empower Medallion", "Enduring Legacy", "Eternal Screams", "Flamewalker", "Fungal Terrain", "Geyser", "Holyflame Link", "Idle Hands", "Lightless Stalker", "Self Sacrifice", "Mountain's Wake", "Oaksworn Flame", "Power Leylines", "Radiance", "Raise Husk", "Serpent Bearer", "Shadow Illusion", "Shadowstep", "Siren's Scales", "Stone Ward", "Stormhunt", "Spirit of Ngamahu", "Suspend in Time", "Thunderous Impact", "Bloodmoon Crystals", "Warmth", "Werewolf Pack"
        ),
        // 1.0.1 활·석궁·창 스킬
        need(WeaponRule(WeaponVisualType.BOW)) to listOf(
            "Blazing Vortex", "Perfect Squall"
        ),
        need(WeaponRule(WeaponVisualType.CROSSBOW)) to listOf(
            "Kinetic Overload"
        ),
        need(WeaponRule(WeaponVisualType.SPEAR)) to listOf(
            "Tasalio's Charge"
        ),
        // 1.0.1 검 스킬 (한손·양손 검 / 양손 검)
        need(WeaponRule(WeaponVisualType.SWORD)) to listOf(
            "Perfect Draw", "Reflection", "Siege of Sands", "Tear Through Reality"
        ),
        need(WeaponRule(WeaponVisualType.SWORD, Handedness.TWO)) to listOf(
            "Arctic Cyclone", "Fangs of Agnar", "Infernal Step"
        ),
        need(WeaponRule(WeaponVisualType.DAGGER)) to listOf(
            "Batwing Brume"
        ),
        need(WeaponRule(WeaponVisualType.MACE)) to listOf(
            "Anchor Drop"
        ),
    )
    // END NEEDS

    private val TABLE: Map<String, SkillWeaponNeed> = buildMap {
        for ((need, names) in GROUPS) names.forEach { name -> put(keyOf(name), need) }
    }

    /** 표에 적힌 이름 수 (테스트가 461종과 맞춰 본다) */
    val declared: Int get() = GROUPS.sumOf { it.second.size }

    /** 실제로 찾을 수 있는 이름 수 (겹친 이름은 하나로 센다) */
    val size: Int get() = TABLE.size

    fun of(skill: SkillLab.Skill): SkillWeaponNeed = of(skill.nameEn, skill.name)

    fun of(nameEn: String, nameKo: String = ""): SkillWeaponNeed {
        needOrNull(nameEn)?.let { return it }
        needOrNull(nameKo)?.let { return it }
        return UNRESTRICTED
    }

    /** 이 이름이 표에 있는지 (검증·리포트용) */
    fun has(nameEn: String, nameKo: String = ""): Boolean =
        needOrNull(nameEn) != null || needOrNull(nameKo) != null

    private fun needOrNull(name: String): SkillWeaponNeed? {
        if (name.isBlank()) return null
        return TABLE[keyOf(name)]
    }

    /** 이름 비교용 — 대소문자·밑줄·하이픈·띄어쓰기 차이를 없앤다 */
    fun keyOf(name: String): String = name
        .lowercase()
        .replace("_", " ")
        .replace("-", " ")
        .replace("'", " ")
        .replace("\u00A0", " ")
        .replace(Regex("\\s+"), " ")
        .trim()
}
