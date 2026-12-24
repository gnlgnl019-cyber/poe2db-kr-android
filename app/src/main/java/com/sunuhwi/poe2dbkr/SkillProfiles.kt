package com.sunuhwi.poe2dbkr

/**
 * 스킬 젬 하나를 인게임 동작으로 옮긴 표.
 *
 * 카탈로그(poe2db_kr.json)의 스킬 젬 547개를 태그와 설명으로 하나씩 분류해 두었다.
 * 나누는 기준은 두 가지다.
 *  - [SkillElement]  : 피해 속성 (물리·화염·냉기·번개·카오스). 이펙트 색과 상태이상이 여기서 갈린다.
 *  - [SkillForm]     : 동작의 형태 (근접 타격·강타·화살·쇠뇌·유탄·투사체·폭발·저주·징표·소환…).
 *                      같은 '번개'라도 하늘에서 떨어지는 낙뢰와 손에서 나가는 연쇄 번개는 다르게 그린다.
 *
 * 표는 선우휘님이 준 스킬 461행 표(`app/src/test/resources/skill-gems-461.tsv`)에서
 * `scripts/apply_skill_tsv.py`가 그대로 옮긴다 — 사용 무기·사용 모션·속성·효과가 표와 같다.
 * 1.0(Conquerors of Wraeclast)에서 새로 들어온 36종(듀얼리스트·섀도우 스킬과 새 혈통·보조 계열)은
 * 태그와 설명을 보고 같은 형식으로 아래 표 끝에 적어 두었다.
 * 그래도 표에 없는 이름은 아래 규칙([SkillProfiles.ofNames])으로 고른다. 이름만 보고 번개로
 * 떨어지는 일이 없도록, 규칙의 기본값은 물리다.
 */
enum class SkillElement(val label: String, val element: DamageElement, val fx: SkillEffectType) {
    PHYSICAL("물리", DamageElement.PHYSICAL, SkillEffectType.MELEE),
    FIRE("화염", DamageElement.FIRE, SkillEffectType.FIRE),
    COLD("냉기", DamageElement.COLD, SkillEffectType.ICE),
    LIGHTNING("번개", DamageElement.LIGHTNING, SkillEffectType.LIGHTNING),
    CHAOS("카오스", DamageElement.CHAOS, SkillEffectType.CHAOS),
}

/** 동작의 형태 — 모션·무기·소환수 행동을 가르는 단위 */
enum class SkillForm(val label: String) {
    /** 한 번 베는 근접 타격 */
    STRIKE("근접 타격"),

    /** 여러 번 이어서 때리는 근접 타격 */
    MULTI_STRIKE("연속 타격"),

    /** 찌르기 */
    STAB("찌르기"),

    /** 가로 휩쓸기 */
    CLEAVE("휩쓸기"),

    /** 지면 강타 */
    SLAM("강타"),

    /** 도약 강타 */
    LEAP_SLAM("도약 강타"),

    /** 지면을 갈라 균열을 만드는 강타 */
    FISSURE("대지 균열"),

    /** 회전하며 베는 기술 (회오리바람·해방자의 전차) */
    WHIRL("회전 베기"),

    /** 회오리 — 제자리에서 소용돌이를 만든다 */
    TWISTER("회오리"),

    /** 선회 공격 — 돌며 전진하는 다단 베기 */
    WHIRLING_ASSAULT("선회 공격"),

    /** 소용돌이 베기 — 와류를 남긴다 */
    WHIRL_SLASH("소용돌이 베기"),

    /** 폭풍의 종 */
    BELL("폭풍의 종"),

    /** 방패로 밀거나 세우는 기술 */
    SHIELD("방패"),

    /** 방패를 던지는 기술 */
    SHIELD_THROW("방패 투척"),

    /** 창 찌르기 */
    SPEAR_THRUST("창 찌르기"),

    /** 창 투척 */
    SPEAR_THROW("창 투척"),

    /** 육척봉 회전 */
    STAFF_SPIN("육척봉 회전"),

    /** 도리깨 휘두르기 */
    FLAIL("도리깨"),

    /** 맨손 연타 */
    UNARMED("맨손"),

    /** 적에게 질주해 때리는 기술 */
    DASH_STRIKE("질주 타격"),

    /** 점멸 타격 — 순간이동해 벤다 */
    FLICKER("점멸 타격"),

    /** 이동기 */
    DASH("이동"),

    /** 바람 칼날 — 부채꼴 참격 파동 */
    WIND("바람 참격"),

    /** 단검을 부채꼴로 던진다 */
    KNIVES("단검 투척"),

    /** 칼날 소용돌이 */
    BLADE_VORTEX("칼날 소용돌이"),

    /** 활 한 발 */
    BOW("활"),

    /** 활 연사 */
    VOLLEY("연발 사격"),

    /** 화살비 */
    ARROW_RAIN("화살비"),

    /** 번개 화살 — 착탄 후 연쇄 */
    LIGHTNING_ARROW("번개 화살"),

    /** 얼음 화살 — 착탄 후 파편 */
    ICE_SHOT("얼음 화살"),

    /** 회오리 사격 */
    TORNADO_SHOT("회오리 사격"),

    /** 쇠뇌 한 발 */
    CROSSBOW("쇠뇌"),

    /** 쇠뇌 연사 */
    CROSSBOW_VOLLEY("쇠뇌 연사"),

    /** 폭발 유탄 — 튕긴 뒤 퓨즈가 타면 터진다 */
    GRENADE("유탄"),

    /** 주문 투사체 */
    PROJECTILE("주문 투사체"),

    /** 카오스 투사체 */
    CHAOS_BOLT("카오스 투사체"),

    /** 전염 — 대상에게 붙어 퍼지는 카오스 지속 피해 */
    CHAOS_SPREAD("전염"),

    /** 연쇄 번개 */
    CHAIN("연쇄 번개"),

    /** 천천히 떠다니는 보주 */
    SPELL_ORB("보주"),

    /** 제자리에서 퍼지는 폭발 */
    ELEMENT_NOVA("폭발 파동"),

    /** 대상 지점에서 터지는 폭발 */
    ELEMENT_BURST("폭발"),

    /** 하늘에서 떨어지는 것 (혜성·운석·얼음태풍) */
    SKY_STRIKE("낙하"),

    /** 하늘에서 내리꽂히는 번개 */
    LIGHTNING_STRIKE("낙뢰"),

    /** 집중 유지 광선 */
    BEAM("광선"),

    /** 지면에 남는 지속 피해 지대 */
    GROUND_DOT("지대"),

    /** 바닥에 새기는 부적·룬 */
    GROUND_RUNE("지면 룬"),

    /** 독·가스 구름 */
    POISON_CLOUD("독구름"),

    /** 독 화살 — 화살이 꽂힌 자리에 독구름이 남는다 */
    POISON_SHOT("독 화살"),

    /** 어둠 — 몸을 어둠으로 감싼다 */
    DARKNESS("어둠"),

    /** 명령 돌풍 — 목표 지점에 주문 돌풍을 일으키고 분신을 남긴다 */
    SPIRIT_GUST("돌풍"),

    /** 소환 */
    MINION("소환"),

    /** 진 소환수에게 명령 */
    COMMAND("명령"),

    /** 저주·사술 — 바닥 마법진과 저주 표식 */
    CURSE("저주"),

    /** 징표 — 대상 하나에 찍는 표식 */
    MARK("징표"),

    /** 사술 폭발 — 걸린 저주를 기폭한다 */
    HEX_BLAST("사술 폭발"),

    /** 덫 */
    TRAP("덫"),

    /** 토템 */
    TOTEM("토템"),

    /** 함성 */
    CRY("함성"),

    /** 깃발 */
    BANNER("깃발"),

    /** 오라 — 몸에서 계속 퍼지는 고리 */
    AURA("오라"),

    /** 자신에게 거는 버프 */
    SELF_BUFF("버프"),

    /** 곰 형상 */
    BEAR("곰"),

    /** 늑대인간 형상 */
    WOLF("늑대인간"),

    /** 와이번 형상 */
    WYVERN("와이번"),

    /** 기름 포화 — 와이번으로 기름을 뿌린다 */
    OIL("기름"),

    /** 기름 유탄 — 기름 단지를 굴려 기름 지대를 만든다 */
    OIL_GRENADE("기름 유탄"),

    /** 전기불꽃 — 지그재그로 기어가는 번개 덩어리 */
    SPARK("전기불꽃"),

    /** 서리 폭탄 — 맥동하는 보주가 뒤에 기폭한다 */
    FROST_BOMB("서리 폭탄"),

    /** 짐승의 포효 — 고개를 젖혀 외친다 */
    BEAST_HOWL("짐승 포효"),
}

/** 카탈로그 한 줄로 만든 스킬의 인게임 동작 */
data class SkillProfile(
    val ko: String,
    val en: String,
    val element: SkillElement,
    val form: SkillForm,
    val weapon: WeaponVisualType,
    /** 소환 스킬이면 어떤 소환수인지 (Minions 키) */
    val minionKey: String? = null,
    /**
     * 표에 적어 둔 그 스킬만의 모션.
     * 같은 형태라도 스킬마다 동작이 달라서(저격은 집중 사격, 폭발 화살은 꽂힌 뒤 폭발) 표가 직접 정한다.
     * 비어 있으면 형태·속성·무기로 고른다 (표에 없는 새 스킬).
     */
    val motionOverride: SkillMotion? = null,
    /** 형태 변환 스킬이면 변신하는 야수 몸 (미리보기가 그 몸으로 싸운다) */
    val beastForm: BeastForm = BeastForm.NONE,
) {
    val motion: SkillMotion get() = motionOverride ?: SkillForms.motionOf(form, element, weapon)
    val label: String get() = if (en.isBlank()) ko else en
}

/** 형태·속성·무기로 실제 모션을 고른다 */
object SkillForms {

    fun motionOf(form: SkillForm, element: SkillElement, weapon: WeaponVisualType): SkillMotion =
        when (form) {
            SkillForm.STRIKE -> SkillMotion.DEFAULT
            // 연속 타격은 대상에게 붙어 여러 번 찌르는 동작이다 (육척봉 연타도 회전이 아니라 찌르기).
            SkillForm.MULTI_STRIKE -> when (weapon) {
                WeaponVisualType.NONE -> SkillMotion.PUNCH
                WeaponVisualType.SPEAR -> SkillMotion.SPEAR_THRUST
                else -> SkillMotion.STAB
            }
            SkillForm.STAB -> SkillMotion.STAB
            SkillForm.CLEAVE -> SkillMotion.CLEAVE
            SkillForm.SLAM -> SkillMotion.SLAM
            SkillForm.LEAP_SLAM -> SkillMotion.LEAP_SLAM
            SkillForm.FISSURE -> SkillMotion.FISSURE
            SkillForm.WHIRL -> SkillMotion.CYCLONE
            SkillForm.TWISTER -> SkillMotion.TWISTER
            SkillForm.SPARK -> SkillMotion.SPARK
            SkillForm.OIL_GRENADE -> SkillMotion.OIL_GRENADE
            SkillForm.FROST_BOMB -> SkillMotion.FROST_BOMB
            SkillForm.BEAST_HOWL -> SkillMotion.BEAST_HOWL
            SkillForm.WHIRLING_ASSAULT -> SkillMotion.WHIRLING_ASSAULT
            SkillForm.WHIRL_SLASH -> SkillMotion.WHIRLING_SLASH
            SkillForm.BELL -> SkillMotion.TEMPEST_BELL
            SkillForm.SHIELD -> SkillMotion.SHIELD_CHARGE
            SkillForm.SHIELD_THROW -> SkillMotion.SPEAR_THROW
            SkillForm.SPEAR_THRUST -> SkillMotion.SPEAR_THRUST
            SkillForm.SPEAR_THROW -> SkillMotion.SPEAR_THROW
            SkillForm.STAFF_SPIN -> SkillMotion.STAFF_SPIN
            SkillForm.FLAIL -> SkillMotion.FLAIL_SWING
            SkillForm.UNARMED -> SkillMotion.PUNCH
            SkillForm.DASH_STRIKE -> SkillMotion.KILLING_PALM
            SkillForm.FLICKER -> SkillMotion.FLICKER
            SkillForm.DASH -> SkillMotion.SHADOW_DASH
            SkillForm.WIND -> SkillMotion.WIND_BLADE
            SkillForm.KNIVES -> SkillMotion.ETHEREAL_KNIVES
            SkillForm.BLADE_VORTEX -> SkillMotion.BLADE_VORTEX
            SkillForm.BOW -> SkillMotion.DEFAULT
            SkillForm.VOLLEY -> SkillMotion.BARRAGE
            SkillForm.ARROW_RAIN -> SkillMotion.ARROW_RAIN
            SkillForm.LIGHTNING_ARROW -> SkillMotion.LIGHTNING_ARROW
            SkillForm.ICE_SHOT -> SkillMotion.ICE_SHOT
            SkillForm.TORNADO_SHOT -> SkillMotion.TORNADO_SHOT
            SkillForm.CROSSBOW -> SkillMotion.CROSSBOW_SHOT
            SkillForm.CROSSBOW_VOLLEY -> SkillMotion.CROSSBOW_VOLLEY
            SkillForm.GRENADE -> when (element) {
                SkillElement.FIRE -> SkillMotion.GRENADE
                SkillElement.COLD -> SkillMotion.FROST_BOMB
                else -> SkillMotion.GRENADE
            }
            SkillForm.PROJECTILE -> when (element) {
                SkillElement.FIRE -> SkillMotion.FIREBALL
                SkillElement.COLD -> SkillMotion.FROST_BOLT
                SkillElement.LIGHTNING -> SkillMotion.LIGHTNING_BOLT
                SkillElement.CHAOS -> SkillMotion.CHAOS_BOLT
                SkillElement.PHYSICAL -> SkillMotion.PHYSICAL_BOLT
            }
            SkillForm.CHAOS_BOLT -> SkillMotion.CHAOS_BOLT
            SkillForm.CHAOS_SPREAD -> SkillMotion.CHAOS_SPREAD
            SkillForm.CHAIN -> SkillMotion.CHAIN_BOLT
            SkillForm.SPELL_ORB -> SkillMotion.SPELL_ORB
            SkillForm.ELEMENT_NOVA -> if (element == SkillElement.COLD) SkillMotion.ICE_NOVA else SkillMotion.ELEMENT_NOVA
            SkillForm.ELEMENT_BURST -> SkillMotion.ELEMENT_BURST
            // 새 스킬은 속성 색으로 떨어지는 낙하 폭격을 쓴다 (혜성은 표에서 COMET을 직접 받는다).
            SkillForm.SKY_STRIKE -> SkillMotion.SKY_BOMBARD
            SkillForm.LIGHTNING_STRIKE -> SkillMotion.LIGHTNING_STRIKE
            SkillForm.BEAM -> SkillMotion.CHANNEL_BEAM
            SkillForm.GROUND_DOT -> SkillMotion.GROUND_ZONE
            SkillForm.GROUND_RUNE -> SkillMotion.GROUND_RUNE
            SkillForm.POISON_CLOUD -> SkillMotion.POISON_CLOUD
            SkillForm.POISON_SHOT -> SkillMotion.POISON_SHOT
            SkillForm.DARKNESS -> SkillMotion.DARKNESS
            SkillForm.SPIRIT_GUST -> SkillMotion.SPIRIT_GUST
            SkillForm.MINION -> SkillMotion.SUMMON
            SkillForm.COMMAND -> SkillMotion.COMMAND
            SkillForm.CURSE -> SkillMotion.CURSE
            SkillForm.MARK -> SkillMotion.MARK
            SkillForm.HEX_BLAST -> SkillMotion.HEX_BURST
            SkillForm.TRAP -> SkillMotion.TRAP
            SkillForm.TOTEM -> SkillMotion.TOTEM
            SkillForm.CRY -> SkillMotion.WAR_CRY
            SkillForm.BANNER -> SkillMotion.BANNER
            SkillForm.AURA -> SkillMotion.AURA_PULSE
            SkillForm.SELF_BUFF -> SkillMotion.SELF_BUFF
            SkillForm.BEAR -> SkillMotion.BEAST_MAUL
            SkillForm.WOLF -> SkillMotion.CLEAVE
            SkillForm.WYVERN -> SkillMotion.WYVERN_BREATH
            SkillForm.OIL -> SkillMotion.OIL_BARRAGE
        }
}

/** 이름으로 스킬의 동작을 찾는다 — 카탈로그 표가 먼저, 없으면 태그·설명 규칙 */
object SkillProfiles {

    private val GEMS: List<SkillProfile> = listOf(
    // BEGIN GEMS — scripts/apply_skill_tsv.py 가 다시 쓴다
    SkillProfile("전염", "Contagion", SkillElement.CHAOS, SkillForm.CHAOS_SPREAD, WeaponVisualType.STAFF, null, SkillMotion.CHAOS_SPREAD),
    SkillProfile("해골 저격수", "Skeletal Sniper", SkillElement.CHAOS, SkillForm.MINION, WeaponVisualType.STAFF, "skeletal sniper", SkillMotion.SUMMON),
    SkillProfile("발굴", "Unearth", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "bone construct", SkillMotion.SUMMON),
    SkillProfile("뼈 창살", "Bone Cage", SkillElement.PHYSICAL, SkillForm.ELEMENT_NOVA, WeaponVisualType.STAFF, null, SkillMotion.ELEMENT_NOVA),
    SkillProfile("쇠약화", "Enfeeble", SkillElement.CHAOS, SkillForm.CURSE, WeaponVisualType.STAFF, null, SkillMotion.CURSE),
    SkillProfile("정수 흡수", "Essence Drain", SkillElement.CHAOS, SkillForm.CHAOS_BOLT, WeaponVisualType.STAFF, null, SkillMotion.CHAOS_BOLT),
    SkillProfile("해골 방화범", "Skeletal Arsonist", SkillElement.FIRE, SkillForm.MINION, WeaponVisualType.STAFF, "skeletal arsonist", SkillMotion.SUMMON),
    SkillProfile("으스스한 연회", "Grim Feast", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("굶주린 무리", "Ravenous Swarm", SkillElement.CHAOS, SkillForm.MINION, WeaponVisualType.STAFF, "ravenous swarm", SkillMotion.SUMMON),
    SkillProfile("고사시키는 존재", "Withering Presence", SkillElement.CHAOS, SkillForm.AURA, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("요양", "Convalescence", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("뼈 폭풍", "Bonestorm", SkillElement.PHYSICAL, SkillForm.PROJECTILE, WeaponVisualType.STAFF, null, SkillMotion.PHYSICAL_BOLT),
    SkillProfile("고통의 공물", "Pain Offering", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("좀비 소환", "Raise Zombie", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "raise zombie", SkillMotion.SUMMON),
    SkillProfile("해골 서리 마법사", "Skeletal Frost Mage", SkillElement.COLD, SkillForm.MINION, WeaponVisualType.STAFF, "skeletal frost mage", SkillMotion.SUMMON),
    SkillProfile("망령 속박", "Bind Spectre", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "bind spectre", SkillMotion.SUMMON),
    SkillProfile("시체 폭발", "Detonate Dead", SkillElement.FIRE, SkillForm.ELEMENT_BURST, WeaponVisualType.STAFF, null, SkillMotion.ELEMENT_BURST),
    SkillProfile("부정한 의식", "Profane Ritual", SkillElement.CHAOS, SkillForm.GROUND_RUNE, WeaponVisualType.STAFF, null, SkillMotion.GROUND_RUNE),
    SkillProfile("취약성", "Vulnerability", SkillElement.PHYSICAL, SkillForm.CURSE, WeaponVisualType.STAFF, null, SkillMotion.CURSE),
    SkillProfile("신성 모독", "Blasphemy", SkillElement.PHYSICAL, SkillForm.AURA, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("소환수 사망 시 시전", "Cast on Minion Death", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("방어 기원", "Barrier Invocation", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("어둠의 제웅", "Dark Effigy", SkillElement.CHAOS, SkillForm.TOTEM, WeaponVisualType.STAFF, null, SkillMotion.TOTEM),
    SkillProfile("절망", "Despair", SkillElement.CHAOS, SkillForm.CURSE, WeaponVisualType.STAFF, null, SkillMotion.CURSE),
    SkillProfile("해골 강탈자", "Skeletal Reaver", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "skeletal reaver", SkillMotion.SUMMON),
    SkillProfile("뼈 공물", "Bone Offering", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("사술 폭발", "Hexblast", SkillElement.CHAOS, SkillForm.HEX_BLAST, WeaponVisualType.STAFF, null, SkillMotion.HEX_BURST),
    SkillProfile("해골 폭풍 마법사", "Skeletal Storm Mage", SkillElement.LIGHTNING, SkillForm.MINION, WeaponVisualType.STAFF, "skeletal storm mage", SkillMotion.SUMMON),
    SkillProfile("해골 돌격병", "Skeletal Brute", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "skeletal brute", SkillMotion.SUMMON),
    SkillProfile("해골 성직자", "Skeletal Cleric", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "skeletal cleric", SkillMotion.SUMMON),
    SkillProfile("영혼 공물", "Soul Offering", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("치명타 시 시전", "Cast on Critical", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("희생", "Sacrifice", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("탈출 사격", "Escape Shot", SkillElement.COLD, SkillForm.ICE_SHOT, WeaponVisualType.BOW, null, SkillMotion.ICE_SHOT),
    SkillProfile("번개 화살", "Lightning Arrow", SkillElement.LIGHTNING, SkillForm.LIGHTNING_ARROW, WeaponVisualType.BOW, null, SkillMotion.LIGHTNING_ARROW),
    SkillProfile("피뢰침", "Lightning Rod", SkillElement.LIGHTNING, SkillForm.GROUND_RUNE, WeaponVisualType.BOW, null, SkillMotion.GROUND_RUNE),
    SkillProfile("독 폭발 화살", "Poisonburst Arrow", SkillElement.CHAOS, SkillForm.POISON_SHOT, WeaponVisualType.BOW, null, SkillMotion.POISON_SHOT),
    SkillProfile("얼어붙는 포화", "Freezing Salvo", SkillElement.COLD, SkillForm.VOLLEY, WeaponVisualType.BOW, null, SkillMotion.BARRAGE),
    SkillProfile("저격", "Snipe", SkillElement.COLD, SkillForm.BOW, WeaponVisualType.BOW, null, SkillMotion.SNIPE),
    SkillProfile("폭풍 소환사 화살", "Stormcaller Arrow", SkillElement.LIGHTNING, SkillForm.LIGHTNING_STRIKE, WeaponVisualType.BOW, null, SkillMotion.LIGHTNING_STRIKE),
    SkillProfile("덩굴 화살", "Vine Arrow", SkillElement.CHAOS, SkillForm.POISON_SHOT, WeaponVisualType.BOW, null, SkillMotion.POISON_SHOT),
    SkillProfile("독성 운반자", "Plague Bearer", SkillElement.CHAOS, SkillForm.AURA, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("바람의 무희", "Wind Dancer", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("천둥의 전령", "Herald of Thunder", SkillElement.LIGHTNING, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("전기 처형의 화살", "Electrocuting Arrow", SkillElement.LIGHTNING, SkillForm.LIGHTNING_ARROW, WeaponVisualType.BOW, null, SkillMotion.LIGHTNING_ARROW),
    SkillProfile("얼음촉 화살", "Ice-Tipped Arrows", SkillElement.COLD, SkillForm.SELF_BUFF, WeaponVisualType.BOW, null, SkillMotion.SELF_BUFF),
    SkillProfile("맹독성 종양", "Toxic Growth", SkillElement.CHAOS, SkillForm.POISON_SHOT, WeaponVisualType.BOW, null, SkillMotion.POISON_SHOT),
    SkillProfile("연발 사격", "Barrage", SkillElement.PHYSICAL, SkillForm.VOLLEY, WeaponVisualType.BOW, null, SkillMotion.BARRAGE),
    SkillProfile("가스 화살", "Gas Arrow", SkillElement.CHAOS, SkillForm.POISON_SHOT, WeaponVisualType.BOW, null, SkillMotion.POISON_SHOT),
    SkillProfile("저격수의 징표", "Sniper's Mark", SkillElement.PHYSICAL, SkillForm.MARK, WeaponVisualType.NONE, null, SkillMotion.MARK),
    SkillProfile("전도성 징표", "Voltaic Mark", SkillElement.LIGHTNING, SkillForm.MARK, WeaponVisualType.NONE, null, SkillMotion.MARK),
    SkillProfile("동결의 징표", "Freezing Mark", SkillElement.COLD, SkillForm.MARK, WeaponVisualType.NONE, null, SkillMotion.MARK),
    SkillProfile("역병의 전령", "Herald of Plague", SkillElement.CHAOS, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("전투 격분", "Combat Frenzy", SkillElement.COLD, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("신기루 궁수", "Mirage Archer", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.BOW, null, SkillMotion.SELF_BUFF),
    SkillProfile("폭발 화살", "Detonating Arrow", SkillElement.FIRE, SkillForm.BOW, WeaponVisualType.BOW, null, SkillMotion.DETONATING_ARROW),
    SkillProfile("얼음 화살", "Ice Shot", SkillElement.COLD, SkillForm.ICE_SHOT, WeaponVisualType.BOW, null, SkillMotion.ICE_SHOT),
    SkillProfile("화살비", "Rain of Arrows", SkillElement.PHYSICAL, SkillForm.ARROW_RAIN, WeaponVisualType.BOW, null, SkillMotion.ARROW_RAIN),
    SkillProfile("감전연쇄 화살", "Shockchain Arrow", SkillElement.LIGHTNING, SkillForm.CHAIN, WeaponVisualType.BOW, null, SkillMotion.CHAIN_BOLT),
    SkillProfile("회오리 사격", "Tornado Shot", SkillElement.PHYSICAL, SkillForm.TORNADO_SHOT, WeaponVisualType.BOW, null, SkillMotion.TORNADO_SHOT),
    SkillProfile("자성 포화", "Magnetic Salvo", SkillElement.LIGHTNING, SkillForm.LIGHTNING_STRIKE, WeaponVisualType.BOW, null, SkillMotion.LIGHTNING_STRIKE),
    SkillProfile("나선 사격 공세", "Spiral Volley", SkillElement.PHYSICAL, SkillForm.WHIRL, WeaponVisualType.BOW, null, SkillMotion.CYCLONE),
    SkillProfile("맹독성 영역", "Toxic Domain", SkillElement.CHAOS, SkillForm.POISON_CLOUD, WeaponVisualType.BOW, null, SkillMotion.POISON_CLOUD),
    SkillProfile("연금술사의 은혜", "Alchemist's Boon", SkillElement.PHYSICAL, SkillForm.AURA, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("로아 탈것", "Rhoa Mount", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.BOW, "rhoa mount", SkillMotion.SUMMON),
    SkillProfile("뼈 박살", "Boneshatter", SkillElement.PHYSICAL, SkillForm.SLAM, WeaponVisualType.MACE, null, SkillMotion.SLAM),
    SkillProfile("지진", "Earthquake", SkillElement.PHYSICAL, SkillForm.SLAM, WeaponVisualType.MACE, null, SkillMotion.SLAM),
    SkillProfile("몰려오는 강타", "Rolling Slam", SkillElement.PHYSICAL, SkillForm.SLAM, WeaponVisualType.MACE, null, SkillMotion.SLAM),
    SkillProfile("방어구 파괴자", "Armour Breaker", SkillElement.PHYSICAL, SkillForm.STRIKE, WeaponVisualType.MACE, null, SkillMotion.ARMOUR_BREAK),
    SkillProfile("지옥불 함성", "Infernal Cry", SkillElement.FIRE, SkillForm.CRY, WeaponVisualType.NONE, null, SkillMotion.WAR_CRY),
    SkillProfile("방패 돌진", "Shield Charge", SkillElement.PHYSICAL, SkillForm.SHIELD, WeaponVisualType.SHIELD, null, SkillMotion.SHIELD_CHARGE),
    SkillProfile("충격파 토템", "Shockwave Totem", SkillElement.PHYSICAL, SkillForm.TOTEM, WeaponVisualType.NONE, null, SkillMotion.TOTEM),
    SkillProfile("철의 수호", "Iron Ward", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("마그마 장벽", "Magma Barrier", SkillElement.FIRE, SkillForm.SELF_BUFF, WeaponVisualType.SHIELD, null, SkillMotion.SELF_BUFF),
    SkillProfile("주운 판금", "Scavenged Plating", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("재의 전령", "Herald of Ash", SkillElement.FIRE, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("녹아내린 폭발", "Molten Blast", SkillElement.FIRE, SkillForm.PROJECTILE, WeaponVisualType.MACE, null, SkillMotion.FIREBALL),
    SkillProfile("완벽한 타격", "Perfect Strike", SkillElement.FIRE, SkillForm.SLAM, WeaponVisualType.MACE, null, SkillMotion.PERFECT_STRIKE),
    SkillProfile("공명하는 방패", "Resonating Shield", SkillElement.PHYSICAL, SkillForm.SHIELD, WeaponVisualType.SHIELD, null, SkillMotion.SHIELD_CHARGE),
    SkillProfile("지면 분쇄", "Earthshatter", SkillElement.PHYSICAL, SkillForm.FISSURE, WeaponVisualType.MACE, null, SkillMotion.FISSURE),
    SkillProfile("도약 강타", "Leap Slam", SkillElement.PHYSICAL, SkillForm.LEAP_SLAM, WeaponVisualType.MACE, null, SkillMotion.LEAP_SLAM),
    SkillProfile("방패의 벽", "Shield Wall", SkillElement.PHYSICAL, SkillForm.SHIELD, WeaponVisualType.SHIELD, null, SkillMotion.SHIELD_CHARGE),
    SkillProfile("화산 균열", "Volcanic Fissure", SkillElement.FIRE, SkillForm.FISSURE, WeaponVisualType.MACE, null, SkillMotion.FISSURE),
    SkillProfile("긴요한 시기", "Time of Need", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("압도적인 존재감", "Overwhelming Presence", SkillElement.PHYSICAL, SkillForm.AURA, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("대장간 망치", "Forge Hammer", SkillElement.FIRE, SkillForm.FISSURE, WeaponVisualType.MACE, null, SkillMotion.FISSURE),
    SkillProfile("보강하는 함성", "Fortifying Cry", SkillElement.PHYSICAL, SkillForm.SHIELD, WeaponVisualType.SHIELD, null, SkillMotion.SHIELD_CHARGE),
    SkillProfile("산산조각", "Sunder", SkillElement.PHYSICAL, SkillForm.FISSURE, WeaponVisualType.MACE, null, SkillMotion.FISSURE),
    SkillProfile("지진 함성", "Seismic Cry", SkillElement.PHYSICAL, SkillForm.CRY, WeaponVisualType.NONE, null, SkillMotion.WAR_CRY),
    SkillProfile("쇄도", "Stampede", SkillElement.PHYSICAL, SkillForm.LEAP_SLAM, WeaponVisualType.MACE, null, SkillMotion.LEAP_SLAM),
    SkillProfile("초과 충전 강타", "Supercharged Slam", SkillElement.PHYSICAL, SkillForm.SLAM, WeaponVisualType.MACE, null, SkillMotion.SLAM),
    SkillProfile("선대의 함성", "Ancestral Cry", SkillElement.FIRE, SkillForm.CRY, WeaponVisualType.NONE, null, SkillMotion.WAR_CRY),
    SkillProfile("선대의 전사 토템", "Ancestral Warrior Totem", SkillElement.PHYSICAL, SkillForm.TOTEM, WeaponVisualType.MACE, null, SkillMotion.TOTEM),
    SkillProfile("신들의 망치", "Hammer of the Gods", SkillElement.PHYSICAL, SkillForm.SLAM, WeaponVisualType.MACE, null, SkillMotion.SLAM),
    SkillProfile("광폭", "Berserk", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("공포의 깃발", "Dread Banner", SkillElement.PHYSICAL, SkillForm.BANNER, WeaponVisualType.NONE, null, SkillMotion.BANNER),
    SkillProfile("화염 벽", "Flame Wall", SkillElement.FIRE, SkillForm.GROUND_DOT, WeaponVisualType.STAFF, null, SkillMotion.FLAME_WALL),
    SkillProfile("서리 폭탄", "Frost Bomb", SkillElement.COLD, SkillForm.FROST_BOMB, WeaponVisualType.STAFF, null, SkillMotion.FROST_BOMB),
    SkillProfile("얼음 폭발", "Ice Nova", SkillElement.COLD, SkillForm.ELEMENT_NOVA, WeaponVisualType.STAFF, null, SkillMotion.ICE_NOVA),
    SkillProfile("전기불꽃", "Spark", SkillElement.LIGHTNING, SkillForm.SPARK, WeaponVisualType.STAFF, null, SkillMotion.SPARK),
    SkillProfile("화염구", "Fireball", SkillElement.FIRE, SkillForm.PROJECTILE, WeaponVisualType.STAFF, null, SkillMotion.FIREBALL),
    SkillProfile("서리 화살침", "Frost Darts", SkillElement.COLD, SkillForm.PROJECTILE, WeaponVisualType.STAFF, null, SkillMotion.FROST_BOLT),
    SkillProfile("살아있는 폭탄", "Living Bomb", SkillElement.FIRE, SkillForm.GROUND_DOT, WeaponVisualType.STAFF, null, SkillMotion.GROUND_ZONE),
    SkillProfile("폭풍 보주", "Orb of Storms", SkillElement.LIGHTNING, SkillForm.SPELL_ORB, WeaponVisualType.STAFF, null, SkillMotion.SPELL_ORB),
    SkillProfile("한기의 방어구", "Arctic Armour", SkillElement.COLD, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("마나 잔류물", "Mana Remnants", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("격노의 유령", "Raging Spirits", SkillElement.FIRE, SkillForm.MINION, WeaponVisualType.STAFF, "raging spirits", SkillMotion.SUMMON),
    SkillProfile("연쇄 번개", "Arc", SkillElement.LIGHTNING, SkillForm.CHAIN, WeaponVisualType.STAFF, null, SkillMotion.CHAIN_BOLT),
    SkillProfile("불씨 일제 사격", "Ember Fusillade", SkillElement.FIRE, SkillForm.PROJECTILE, WeaponVisualType.STAFF, null, SkillMotion.FIREBALL),
    SkillProfile("서리 구체", "Frostbolt", SkillElement.COLD, SkillForm.PROJECTILE, WeaponVisualType.STAFF, null, SkillMotion.FROST_BOLT),
    SkillProfile("돌발", "Snap", SkillElement.COLD, SkillForm.ELEMENT_BURST, WeaponVisualType.STAFF, null, SkillMotion.ELEMENT_BURST),
    SkillProfile("원소 약화", "Elemental Weakness", SkillElement.CHAOS, SkillForm.CURSE, WeaponVisualType.STAFF, null, SkillMotion.CURSE),
    SkillProfile("마나 폭풍", "Mana Tempest", SkillElement.LIGHTNING, SkillForm.GROUND_DOT, WeaponVisualType.STAFF, null, SkillMotion.GROUND_ZONE),
    SkillProfile("시간의 사슬", "Temporal Chains", SkillElement.CHAOS, SkillForm.CURSE, WeaponVisualType.STAFF, null, SkillMotion.CURSE),
    SkillProfile("점멸", "Blink", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("원소 착취", "Siphon Elements", SkillElement.FIRE, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("원소 기원", "Elemental Invocation", SkillElement.COLD, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("서리 방벽", "Frost Wall", SkillElement.COLD, SkillForm.GROUND_RUNE, WeaponVisualType.STAFF, null, SkillMotion.GROUND_RUNE),
    SkillProfile("소각", "Incinerate", SkillElement.FIRE, SkillForm.BEAM, WeaponVisualType.STAFF, null, SkillMotion.CHANNEL_BEAM),
    SkillProfile("번개 차원 이동", "Lightning Warp", SkillElement.LIGHTNING, SkillForm.LIGHTNING_STRIKE, WeaponVisualType.STAFF, null, SkillMotion.LIGHTNING_STRIKE),
    SkillProfile("구형 번개", "Ball Lightning", SkillElement.LIGHTNING, SkillForm.SPELL_ORB, WeaponVisualType.STAFF, null, SkillMotion.SPELL_ORB),
    SkillProfile("혜성", "Comet", SkillElement.COLD, SkillForm.SKY_STRIKE, WeaponVisualType.STAFF, null, SkillMotion.COMET),
    SkillProfile("화염 폭풍", "Firestorm", SkillElement.FIRE, SkillForm.SKY_STRIKE, WeaponVisualType.STAFF, null, SkillMotion.SKY_BOMBARD),
    SkillProfile("겨울의 눈", "Eye of Winter", SkillElement.COLD, SkillForm.SPELL_ORB, WeaponVisualType.STAFF, null, SkillMotion.SPELL_ORB),
    SkillProfile("화염파", "Flameblast", SkillElement.FIRE, SkillForm.ELEMENT_NOVA, WeaponVisualType.STAFF, null, SkillMotion.ELEMENT_NOVA),
    SkillProfile("번개 도관", "Lightning Conduit", SkillElement.LIGHTNING, SkillForm.ELEMENT_NOVA, WeaponVisualType.STAFF, null, SkillMotion.ELEMENT_NOVA),
    SkillProfile("대마법사", "Archmage", SkillElement.LIGHTNING, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("원소 상태 이상 시 시전", "Cast on Elemental Ailment", SkillElement.COLD, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("원소 융합", "Elemental Conflux", SkillElement.FIRE, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("철수", "Disengage", SkillElement.PHYSICAL, SkillForm.DASH, WeaponVisualType.SPEAR, null, SkillMotion.SHADOW_DASH),
    SkillProfile("폭발 창", "Explosive Spear", SkillElement.FIRE, SkillForm.SPEAR_THROW, WeaponVisualType.SPEAR, null, SkillMotion.SPEAR_THROW),
    SkillProfile("돌개바람", "Twister", SkillElement.PHYSICAL, SkillForm.TWISTER, WeaponVisualType.SPEAR, null, SkillMotion.TWISTER),
    SkillProfile("소용돌이 베기", "Whirling Slash", SkillElement.PHYSICAL, SkillForm.WHIRL_SLASH, WeaponVisualType.SPEAR, null, SkillMotion.WHIRLING_SLASH),
    SkillProfile("약자 솎아내기", "Cull The Weak", SkillElement.PHYSICAL, SkillForm.DASH_STRIKE, WeaponVisualType.SPEAR, null, SkillMotion.KILLING_PALM),
    SkillProfile("서리의 송곳니", "Fangs of Frost", SkillElement.COLD, SkillForm.STAB, WeaponVisualType.SPEAR, null, SkillMotion.STAB),
    SkillProfile("번개 창", "Lightning Spear", SkillElement.LIGHTNING, SkillForm.SPEAR_THROW, WeaponVisualType.SPEAR, null, SkillMotion.SPEAR_THROW),
    SkillProfile("갈퀴질", "Rake", SkillElement.PHYSICAL, SkillForm.DASH_STRIKE, WeaponVisualType.SPEAR, null, SkillMotion.KILLING_PALM),
    SkillProfile("피의 전령", "Herald of Blood", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("신속한 공격", "Rapid Assault", SkillElement.PHYSICAL, SkillForm.MULTI_STRIKE, WeaponVisualType.SPEAR, null, SkillMotion.SPEAR_THRUST),
    SkillProfile("창의 지대", "Spearfield", SkillElement.PHYSICAL, SkillForm.FISSURE, WeaponVisualType.SPEAR, null, SkillMotion.FISSURE),
    SkillProfile("폭풍의 창", "Storm Lance", SkillElement.LIGHTNING, SkillForm.SPEAR_THROW, WeaponVisualType.SPEAR, null, SkillMotion.SPEAR_THROW),
    SkillProfile("피의 사냥", "Blood Hunt", SkillElement.PHYSICAL, SkillForm.DASH_STRIKE, WeaponVisualType.SPEAR, null, SkillMotion.KILLING_PALM),
    SkillProfile("빙하 창", "Glacial Lance", SkillElement.COLD, SkillForm.SPEAR_THROW, WeaponVisualType.SPEAR, null, SkillMotion.SPEAR_THROW),
    SkillProfile("짐승 길들이기", "Tame Beast", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "tame beast", SkillMotion.SUMMON),
    SkillProfile("마름쇠의 발자취", "Trail of Caltrops", SkillElement.PHYSICAL, SkillForm.AURA, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("피사냥개의 징표", "Bloodhound's Mark", SkillElement.PHYSICAL, SkillForm.MARK, WeaponVisualType.NONE, null, SkillMotion.MARK),
    SkillProfile("원시 타격", "Primal Strikes", SkillElement.LIGHTNING, SkillForm.STAB, WeaponVisualType.SPEAR, null, SkillMotion.STAB),
    SkillProfile("천둥 같은 도약", "Thunderous Leap", SkillElement.LIGHTNING, SkillForm.LEAP_SLAM, WeaponVisualType.SPEAR, null, SkillMotion.LEAP_SLAM),
    SkillProfile("원소 작렬", "Elemental Sundering", SkillElement.COLD, SkillForm.ELEMENT_NOVA, WeaponVisualType.SPEAR, null, SkillMotion.ICE_NOVA),
    SkillProfile("와류 기병창", "Whirlwind Lance", SkillElement.PHYSICAL, SkillForm.SPEAR_THROW, WeaponVisualType.SPEAR, null, SkillMotion.SPEAR_THROW),
    SkillProfile("솔라리스의 창", "Spear of Solaris", SkillElement.FIRE, SkillForm.SPEAR_THROW, WeaponVisualType.SPEAR, null, SkillMotion.SPEAR_THROW),
    SkillProfile("바람 독사의 광분", "Wind Serpent's Fury", SkillElement.PHYSICAL, SkillForm.WHIRL, WeaponVisualType.SPEAR, null, SkillMotion.CYCLONE),
    SkillProfile("삼위일체", "Trinity", SkillElement.FIRE, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("방어구 관통 탄환", "Armour Piercing Rounds", SkillElement.PHYSICAL, SkillForm.CROSSBOW, WeaponVisualType.CROSSBOW, null, SkillMotion.CROSSBOW_SHOT),
    SkillProfile("폭발 유탄", "Explosive Grenade", SkillElement.FIRE, SkillForm.GRENADE, WeaponVisualType.CROSSBOW, null, SkillMotion.GRENADE),
    SkillProfile("파편 탄환", "Fragmentation Rounds", SkillElement.COLD, SkillForm.CROSSBOW_VOLLEY, WeaponVisualType.CROSSBOW, null, SkillMotion.CROSSBOW_VOLLEY),
    SkillProfile("영구 결빙 볼트", "Permafrost Bolts", SkillElement.COLD, SkillForm.CROSSBOW_VOLLEY, WeaponVisualType.CROSSBOW, null, SkillMotion.CROSSBOW_VOLLEY),
    SkillProfile("섬광 유탄", "Flash Grenade", SkillElement.PHYSICAL, SkillForm.GRENADE, WeaponVisualType.CROSSBOW, null, SkillMotion.GRENADE),
    SkillProfile("고속 탄환", "High Velocity Rounds", SkillElement.PHYSICAL, SkillForm.CROSSBOW, WeaponVisualType.CROSSBOW, null, SkillMotion.CROSSBOW_SHOT),
    SkillProfile("소이 사격", "Incendiary Shot", SkillElement.FIRE, SkillForm.CROSSBOW_VOLLEY, WeaponVisualType.CROSSBOW, null, SkillMotion.CROSSBOW_VOLLEY),
    SkillProfile("소모", "Attrition", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("전쟁 깃발", "War Banner", SkillElement.PHYSICAL, SkillForm.BANNER, WeaponVisualType.NONE, null, SkillMotion.BANNER),
    SkillProfile("충격 파편", "Galvanic Shards", SkillElement.LIGHTNING, SkillForm.CROSSBOW_VOLLEY, WeaponVisualType.CROSSBOW, null, SkillMotion.CROSSBOW_VOLLEY),
    SkillProfile("얼음 파편", "Ice Shards", SkillElement.COLD, SkillForm.CROSSBOW_VOLLEY, WeaponVisualType.CROSSBOW, null, SkillMotion.CROSSBOW_VOLLEY),
    SkillProfile("신속한 사격", "Rapid Shot", SkillElement.FIRE, SkillForm.CROSSBOW_VOLLEY, WeaponVisualType.CROSSBOW, null, SkillMotion.CROSSBOW_VOLLEY),
    SkillProfile("가스 유탄", "Gas Grenade", SkillElement.FIRE, SkillForm.GRENADE, WeaponVisualType.CROSSBOW, null, SkillMotion.GRENADE),
    SkillProfile("포대 쇠뇌", "Artillery Ballista", SkillElement.PHYSICAL, SkillForm.TOTEM, WeaponVisualType.CROSSBOW, null, SkillMotion.TOTEM),
    SkillProfile("폭발성 사격", "Explosive Shot", SkillElement.FIRE, SkillForm.GRENADE, WeaponVisualType.CROSSBOW, null, SkillMotion.GRENADE),
    SkillProfile("빙하 볼트", "Glacial Bolt", SkillElement.COLD, SkillForm.CROSSBOW, WeaponVisualType.CROSSBOW, null, SkillMotion.CROSSBOW_SHOT),
    SkillProfile("전도성 유탄", "Voltaic Grenade", SkillElement.LIGHTNING, SkillForm.GRENADE, WeaponVisualType.CROSSBOW, null, SkillMotion.GRENADE),
    SkillProfile("저항의 깃발", "Defiance Banner", SkillElement.PHYSICAL, SkillForm.BANNER, WeaponVisualType.NONE, null, SkillMotion.BANNER),
    SkillProfile("파편 청소부", "Shard Scavenger", SkillElement.COLD, SkillForm.SELF_BUFF, WeaponVisualType.CROSSBOW, null, SkillMotion.SELF_BUFF),
    SkillProfile("기름 유탄", "Oil Grenade", SkillElement.FIRE, SkillForm.OIL_GRENADE, WeaponVisualType.CROSSBOW, null, SkillMotion.OIL_GRENADE),
    SkillProfile("공성 쇠뇌", "Siege Ballista", SkillElement.PHYSICAL, SkillForm.TOTEM, WeaponVisualType.CROSSBOW, null, SkillMotion.TOTEM),
    SkillProfile("태풍 파열 볼트", "Stormblast Bolts", SkillElement.LIGHTNING, SkillForm.CROSSBOW_VOLLEY, WeaponVisualType.CROSSBOW, null, SkillMotion.CROSSBOW_VOLLEY),
    SkillProfile("비상 재장전", "Emergency Reload", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.CROSSBOW, null, SkillMotion.SELF_BUFF),
    SkillProfile("우박폭풍 탄환", "Hailstorm Rounds", SkillElement.COLD, SkillForm.CROSSBOW_VOLLEY, WeaponVisualType.CROSSBOW, null, SkillMotion.CROSSBOW_VOLLEY),
    SkillProfile("박격포 대포", "Mortar Cannon", SkillElement.FIRE, SkillForm.TOTEM, WeaponVisualType.CROSSBOW, null, SkillMotion.TOTEM),
    SkillProfile("감전 파열 탄환", "Shockburst Rounds", SkillElement.LIGHTNING, SkillForm.CROSSBOW_VOLLEY, WeaponVisualType.CROSSBOW, null, SkillMotion.CROSSBOW_VOLLEY),
    SkillProfile("집속 유탄", "Cluster Grenade", SkillElement.FIRE, SkillForm.GRENADE, WeaponVisualType.CROSSBOW, null, SkillMotion.GRENADE),
    SkillProfile("플라스마 폭발", "Plasma Blast", SkillElement.LIGHTNING, SkillForm.LIGHTNING_STRIKE, WeaponVisualType.CROSSBOW, null, SkillMotion.LIGHTNING_STRIKE),
    SkillProfile("공성 폭포", "Siege Cascade", SkillElement.PHYSICAL, SkillForm.ARROW_RAIN, WeaponVisualType.CROSSBOW, null, SkillMotion.ARROW_RAIN),
    SkillProfile("충전 제어", "Charge Regulation", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("떨어지는 천둥", "Falling Thunder", SkillElement.LIGHTNING, SkillForm.LEAP_SLAM, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.LEAP_SLAM),
    SkillProfile("얼어붙은 궤적", "Frozen Locus", SkillElement.COLD, SkillForm.LEAP_SLAM, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.LEAP_SLAM),
    SkillProfile("빙하 폭포", "Glacial Cascade", SkillElement.COLD, SkillForm.GROUND_DOT, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.GROUND_ZONE),
    SkillProfile("살상 장법", "Killing Palm", SkillElement.PHYSICAL, SkillForm.DASH_STRIKE, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.KILLING_PALM),
    SkillProfile("충격 장법", "Staggering Palm", SkillElement.PHYSICAL, SkillForm.DASH_STRIKE, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.KILLING_PALM),
    SkillProfile("폭풍의 종", "Tempest Bell", SkillElement.PHYSICAL, SkillForm.BELL, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.TEMPEST_BELL),
    SkillProfile("바람 폭발", "Wind Blast", SkillElement.PHYSICAL, SkillForm.WIND, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.WIND_BLADE),
    SkillProfile("혼의 춤", "Ghost Dance", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("얼음의 전령", "Herald of Ice", SkillElement.COLD, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("얼음 타격", "Ice Strike", SkillElement.COLD, SkillForm.MULTI_STRIKE, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.STAB),
    SkillProfile("폭풍의 질풍", "Tempest Flurry", SkillElement.LIGHTNING, SkillForm.MULTI_STRIKE, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.STAB),
    SkillProfile("뜀틀 충격", "Vaulting Impact", SkillElement.PHYSICAL, SkillForm.LEAP_SLAM, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.LEAP_SLAM),
    SkillProfile("착취 타격", "Siphoning Strike", SkillElement.LIGHTNING, SkillForm.DASH_STRIKE, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.KILLING_PALM),
    SkillProfile("폭풍 파도", "Storm Wave", SkillElement.LIGHTNING, SkillForm.WIND, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.WIND_BLADE),
    SkillProfile("서리의 파도", "Wave of Frost", SkillElement.COLD, SkillForm.WIND, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.WIND_BLADE),
    SkillProfile("지속되는 환상", "Lingering Illusion", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("충전 지팡이", "Charged Staff", SkillElement.LIGHTNING, SkillForm.STAFF_SPIN, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.STAFF_SPIN),
    SkillProfile("차율라의 손", "Hand of Chayula", SkillElement.CHAOS, SkillForm.DASH_STRIKE, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.KILLING_PALM),
    SkillProfile("파괴의 주문", "Mantra of Destruction", SkillElement.CHAOS, SkillForm.SELF_BUFF, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("격파 장법", "Shattering Palm", SkillElement.COLD, SkillForm.DASH_STRIKE, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.KILLING_PALM),
    SkillProfile("선회 공격", "Whirling Assault", SkillElement.PHYSICAL, SkillForm.WHIRLING_ASSAULT, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.WHIRLING_ASSAULT),
    SkillProfile("점멸 타격", "Flicker Strike", SkillElement.PHYSICAL, SkillForm.FLICKER, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.FLICKER),
    SkillProfile("몰려드는 폭풍", "Gathering Storm", SkillElement.LIGHTNING, SkillForm.STAFF_SPIN, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.STAFF_SPIN),
    SkillProfile("회피 구르기 시 시전", "Cast on Dodge", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("수확자의 기원", "Reaper's Invocation", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("얽어매기", "Entangle", SkillElement.PHYSICAL, SkillForm.GROUND_DOT, WeaponVisualType.STAFF, null, SkillMotion.GROUND_ZONE),
    SkillProfile("분개한 강타", "Furious Slam", SkillElement.PHYSICAL, SkillForm.BEAR, WeaponVisualType.NONE, null, SkillMotion.BEAST_MAUL, BeastForm.BEAR),
    SkillProfile("달의 공격", "Lunar Assault", SkillElement.COLD, SkillForm.WOLF, WeaponVisualType.NONE, null, SkillMotion.CLEAVE, BeastForm.WEREWOLF),
    SkillProfile("화산", "Volcano", SkillElement.FIRE, SkillForm.GROUND_DOT, WeaponVisualType.STAFF, null, SkillMotion.GROUND_ZONE),
    SkillProfile("몰려오는 마그마", "Rolling Magma", SkillElement.FIRE, SkillForm.WYVERN, WeaponVisualType.NONE, null, SkillMotion.WYVERN_BREATH, BeastForm.WYVERN),
    SkillProfile("날개 돌풍", "Wing Blast", SkillElement.PHYSICAL, SkillForm.WYVERN, WeaponVisualType.NONE, null, SkillMotion.WYVERN_BREATH, BeastForm.WYVERN),
    SkillProfile("급습", "Pounce", SkillElement.PHYSICAL, SkillForm.LEAP_SLAM, WeaponVisualType.NONE, null, SkillMotion.LEAP_SLAM, BeastForm.WEREWOLF),
    SkillProfile("가시밭", "Briarpatch", SkillElement.PHYSICAL, SkillForm.AURA, WeaponVisualType.STAFF, null, SkillMotion.AURA_PULSE),
    SkillProfile("야만적인 광분", "Savage Fury", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("산의 광분", "Fury of the Mountain", SkillElement.FIRE, SkillForm.BEAR, WeaponVisualType.NONE, null, SkillMotion.BEAST_MAUL, BeastForm.BEAR),
    SkillProfile("뇌우", "Thunderstorm", SkillElement.LIGHTNING, SkillForm.SKY_STRIKE, WeaponVisualType.STAFF, null, SkillMotion.SKY_BOMBARD),
    SkillProfile("한기의 울부짖음", "Arctic Howl", SkillElement.COLD, SkillForm.CRY, WeaponVisualType.NONE, null, SkillMotion.WAR_CRY, BeastForm.WEREWOLF),
    SkillProfile("포식", "Devour", SkillElement.PHYSICAL, SkillForm.WYVERN, WeaponVisualType.NONE, null, SkillMotion.WYVERN_BREATH, BeastForm.WYVERN),
    SkillProfile("사나운 포효", "Ferocious Roar", SkillElement.PHYSICAL, SkillForm.BEAST_HOWL, WeaponVisualType.NONE, null, SkillMotion.BEAST_HOWL, BeastForm.BEAR),
    SkillProfile("주문 토템", "Spell Totem", SkillElement.PHYSICAL, SkillForm.TOTEM, WeaponVisualType.STAFF, null, SkillMotion.TOTEM),
    SkillProfile("십자 베기", "Cross Slash", SkillElement.COLD, SkillForm.WOLF, WeaponVisualType.NONE, null, SkillMotion.CLEAVE, BeastForm.WEREWOLF),
    SkillProfile("껍질피부", "Barkskin", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("늑대 무리", "Wolf Pack", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "wolf pack", SkillMotion.SUMMON),
    SkillProfile("기름 포화", "Oil Barrage", SkillElement.LIGHTNING, SkillForm.OIL, WeaponVisualType.NONE, null, SkillMotion.OIL_BARRAGE, BeastForm.WYVERN),
    SkillProfile("몸부림치는 덩굴", "Thrashing Vines", SkillElement.PHYSICAL, SkillForm.GROUND_DOT, WeaponVisualType.STAFF, null, SkillMotion.GROUND_ZONE),
    SkillProfile("광란", "Rampage", SkillElement.PHYSICAL, SkillForm.BEAR, WeaponVisualType.NONE, null, SkillMotion.BEAST_MAUL, BeastForm.BEAR),
    SkillProfile("회오리", "Tornado", SkillElement.PHYSICAL, SkillForm.TWISTER, WeaponVisualType.STAFF, null, SkillMotion.TWISTER),
    SkillProfile("걸어다니는 대재난", "Walking Calamity", SkillElement.FIRE, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF, BeastForm.BEAR),
    SkillProfile("달의 축복", "Lunar Blessing", SkillElement.COLD, SkillForm.CRY, WeaponVisualType.NONE, null, SkillMotion.WAR_CRY, BeastForm.WEREWOLF),
    SkillProfile("화염 숨결", "Flame Breath", SkillElement.FIRE, SkillForm.WYVERN, WeaponVisualType.NONE, null, SkillMotion.WYVERN_BREATH, BeastForm.WYVERN),
    SkillProfile("영원한 격노", "Eternal Rage", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("야생의 기원", "Feral Invocation", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("사나운 발톱", "Maul", SkillElement.PHYSICAL, SkillForm.BEAR, WeaponVisualType.NONE, null, SkillMotion.BEAST_MAUL, BeastForm.BEAR),
    SkillProfile("도끼 베기", "Axe Slash", SkillElement.PHYSICAL, SkillForm.CLEAVE, WeaponVisualType.AXE, null, SkillMotion.CLEAVE),
    SkillProfile("철퇴 타격", "Mace Strike", SkillElement.PHYSICAL, SkillForm.STRIKE, WeaponVisualType.MACE, null, SkillMotion.DEFAULT),
    SkillProfile("검 베기", "Sword Slash", SkillElement.PHYSICAL, SkillForm.STRIKE, WeaponVisualType.SWORD, null, SkillMotion.DEFAULT),
    SkillProfile("활 사격", "Bow Shot", SkillElement.PHYSICAL, SkillForm.BOW, WeaponVisualType.BOW, null, SkillMotion.DEFAULT),
    SkillProfile("클로 찌르기", "Claw Stab", SkillElement.PHYSICAL, SkillForm.STAB, WeaponVisualType.CLAW, null, SkillMotion.STAB),
    SkillProfile("석궁 사격", "Crossbow Shot", SkillElement.PHYSICAL, SkillForm.CROSSBOW, WeaponVisualType.CROSSBOW, null, SkillMotion.CROSSBOW_SHOT),
    SkillProfile("단검 찌르기", "Dagger Stab", SkillElement.PHYSICAL, SkillForm.STAB, WeaponVisualType.DAGGER, null, SkillMotion.STAB),
    SkillProfile("도리깨 타격", "Flail Strike", SkillElement.PHYSICAL, SkillForm.FLAIL, WeaponVisualType.FLAIL, null, SkillMotion.FLAIL_SWING),
    SkillProfile("육척봉 타격", "Quarterstaff Strike", SkillElement.PHYSICAL, SkillForm.STAFF_SPIN, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.STAFF_SPIN),
    SkillProfile("창 찌르기", "Spear Stab", SkillElement.PHYSICAL, SkillForm.SPEAR_THRUST, WeaponVisualType.SPEAR, null, SkillMotion.SPEAR_THRUST),
    SkillProfile("창 투척", "Spear Throw", SkillElement.PHYSICAL, SkillForm.SPEAR_THROW, WeaponVisualType.SPEAR, null, SkillMotion.SPEAR_THROW),
    SkillProfile("주먹질", "Punch", SkillElement.PHYSICAL, SkillForm.UNARMED, WeaponVisualType.NONE, null, SkillMotion.PUNCH),
    SkillProfile("발기기", "Shred", SkillElement.COLD, SkillForm.MULTI_STRIKE, WeaponVisualType.NONE, null, SkillMotion.STAB, BeastForm.WEREWOLF),
    SkillProfile("분리", "Rend", SkillElement.LIGHTNING, SkillForm.CLEAVE, WeaponVisualType.NONE, null, SkillMotion.CLEAVE, BeastForm.WYVERN),
    SkillProfile("심연의 맹약", "Abyssal Pact", SkillElement.PHYSICAL, SkillForm.ELEMENT_BURST, WeaponVisualType.STAFF, null, SkillMotion.ELEMENT_BURST),
    SkillProfile("촉발", "Unleash", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("뼈 폭발", "Bone Blast", SkillElement.PHYSICAL, SkillForm.GROUND_RUNE, WeaponVisualType.STAFF, null, SkillMotion.GROUND_RUNE),
    SkillProfile("카오스 화살", "Chaos Bolt", SkillElement.CHAOS, SkillForm.CHAOS_BOLT, WeaponVisualType.STAFF, null, SkillMotion.CHAOS_BOLT),
    SkillProfile("똬리를 트는 볼트", "Coiling Bolts", SkillElement.CHAOS, SkillForm.CHAOS_BOLT, WeaponVisualType.STAFF, null, SkillMotion.CHAOS_BOLT),
    SkillProfile("어둠의 서약", "Dark Pact", SkillElement.CHAOS, SkillForm.ELEMENT_BURST, WeaponVisualType.STAFF, null, SkillMotion.ELEMENT_BURST),
    SkillProfile("단련", "Discipline", SkillElement.PHYSICAL, SkillForm.AURA, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("피폐의 폭발", "Enervating Nova", SkillElement.LIGHTNING, SkillForm.ELEMENT_NOVA, WeaponVisualType.STAFF, null, SkillMotion.ELEMENT_NOVA),
    SkillProfile("방혈", "Exsanguinate", SkillElement.PHYSICAL, SkillForm.ELEMENT_BURST, WeaponVisualType.STAFF, null, SkillMotion.ELEMENT_BURST),
    SkillProfile("육체의 연회", "Feast of Flesh", SkillElement.PHYSICAL, SkillForm.ELEMENT_BURST, WeaponVisualType.STAFF, null, SkillMotion.ELEMENT_BURST),
    SkillProfile("화염 화살", "Firebolt", SkillElement.FIRE, SkillForm.PROJECTILE, WeaponVisualType.STAFF, null, SkillMotion.FIREBALL),
    SkillProfile("동결의 파편", "Freezing Shards", SkillElement.COLD, SkillForm.PROJECTILE, WeaponVisualType.STAFF, null, SkillMotion.FROST_BOLT),
    SkillProfile("노호", "Fulmination", SkillElement.LIGHTNING, SkillForm.AURA, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("충격장", "Galvanic Field", SkillElement.LIGHTNING, SkillForm.AURA, WeaponVisualType.STAFF, null, SkillMotion.AURA_PULSE),
    SkillProfile("얼음의 심장", "Heart of Ice", SkillElement.COLD, SkillForm.AURA, WeaponVisualType.STAFF, null, SkillMotion.AURA_PULSE),
    SkillProfile("부정함", "Impurity", SkillElement.CHAOS, SkillForm.AURA, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("적의", "Malice", SkillElement.PHYSICAL, SkillForm.AURA, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("마나 고갈", "Mana Drain", SkillElement.PHYSICAL, SkillForm.BEAM, WeaponVisualType.STAFF, null, SkillMotion.CHANNEL_BEAM),
    SkillProfile("굴절의 거울", "Mirror of Refraction", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("흘려보내기", "Parry", SkillElement.PHYSICAL, SkillForm.SHIELD, WeaponVisualType.SHIELD, null, SkillMotion.SHIELD_CHARGE),
    SkillProfile("권능 착취", "Power Siphon", SkillElement.PHYSICAL, SkillForm.BEAM, WeaponVisualType.STAFF, null, SkillMotion.CHANNEL_BEAM),
    SkillProfile("불의 순수함", "Purity of Fire", SkillElement.FIRE, SkillForm.AURA, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("얼음의 순수함", "Purity of Ice", SkillElement.COLD, SkillForm.AURA, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("번개의 순수함", "Purity of Lightning", SkillElement.LIGHTNING, SkillForm.AURA, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("낫질", "Reap", SkillElement.PHYSICAL, SkillForm.WIND, WeaponVisualType.STAFF, null, SkillMotion.WIND_BLADE),
    SkillProfile("방패 들기", "Raise Shield", SkillElement.PHYSICAL, SkillForm.SHIELD, WeaponVisualType.SHIELD, null, SkillMotion.SHIELD_CHARGE),
    SkillProfile("힘의 부적", "Sigil of Power", SkillElement.PHYSICAL, SkillForm.GROUND_RUNE, WeaponVisualType.STAFF, null, SkillMotion.GROUND_RUNE),
    SkillProfile("해골 전사", "Skeletal Warrior", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "skeletal warrior", SkillMotion.SUMMON),
    SkillProfile("태양의 보주", "Solar Orb", SkillElement.FIRE, SkillForm.SPELL_ORB, WeaponVisualType.STAFF, null, SkillMotion.SPELL_ORB),
    SkillProfile("영혼 분리", "Soulrend", SkillElement.CHAOS, SkillForm.CHAOS_BOLT, WeaponVisualType.STAFF, null, SkillMotion.CHAOS_BOLT),
    SkillProfile("주문투척", "Spellslinger", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("고조되는 음모", "Spiraling Conspiracy", SkillElement.CHAOS, SkillForm.MINION, WeaponVisualType.STAFF, "mist raven swarm", SkillMotion.SUMMON),
    SkillProfile("신성화", "Consecrate", SkillElement.PHYSICAL, SkillForm.GROUND_RUNE, WeaponVisualType.STAFF, null, SkillMotion.GROUND_RUNE),
    SkillProfile("시체 불덩이", "Volatile Dead", SkillElement.FIRE, SkillForm.ELEMENT_BURST, WeaponVisualType.STAFF, null, SkillMotion.ELEMENT_BURST),
    SkillProfile("위축", "Wither", SkillElement.CHAOS, SkillForm.BEAM, WeaponVisualType.STAFF, null, SkillMotion.CHANNEL_BEAM),
    SkillProfile("아니무스 교환", "Animus Exchange", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("아니무스 파편", "Animus Splinters", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("원통한 망자", "Bitter Dead", SkillElement.COLD, SkillForm.ELEMENT_NOVA, WeaponVisualType.STAFF, null, SkillMotion.ICE_NOVA),
    SkillProfile("전도성 룬", "Conductive Runes", SkillElement.LIGHTNING, SkillForm.LIGHTNING_STRIKE, WeaponVisualType.NONE, null, SkillMotion.LIGHTNING_STRIKE),
    SkillProfile("생체 폭발", "Detonate Living", SkillElement.PHYSICAL, SkillForm.ELEMENT_BURST, WeaponVisualType.STAFF, null, SkillMotion.ELEMENT_BURST),
    SkillProfile("영원한 행진", "Eternal March", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "eternal march", SkillMotion.SUMMON),
    SkillProfile("폭발성 변형", "Explosive Transmutation", SkillElement.PHYSICAL, SkillForm.ELEMENT_NOVA, WeaponVisualType.STAFF, null, SkillMotion.ELEMENT_NOVA),
    SkillProfile("과거의 조각", "Fragments Of The Past", SkillElement.COLD, SkillForm.SKY_STRIKE, WeaponVisualType.NONE, null, SkillMotion.SKY_BOMBARD),
    SkillProfile("서리불꽃 폭발", "Frostflame Nova", SkillElement.FIRE, SkillForm.ELEMENT_NOVA, WeaponVisualType.STAFF, null, SkillMotion.ELEMENT_NOVA),
    SkillProfile("으스스한 기둥", "Grim Pillars", SkillElement.COLD, SkillForm.SKY_STRIKE, WeaponVisualType.STAFF, null, SkillMotion.SKY_BOMBARD),
    SkillProfile("공허의 껍데기", "Hollow Shell", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("지맥", "Leylines", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("베리시움 동력 공급", "Powered by Verisium", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("칼날의 비", "Rain of Blades", SkillElement.PHYSICAL, SkillForm.ARROW_RAIN, WeaponVisualType.SWORD, null, SkillMotion.ARROW_RAIN),
    SkillProfile("부인", "Refutation", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("칼구르의 잔류물", "Remnants of Kalguur", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("반발", "Repulsion", SkillElement.PHYSICAL, SkillForm.CURSE, WeaponVisualType.STAFF, null, SkillMotion.CURSE),
    SkillProfile("룬의 유예", "Runic Reprieve", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("하늘 붕괴", "Skyfall", SkillElement.COLD, SkillForm.SKY_STRIKE, WeaponVisualType.STAFF, null, SkillMotion.SKY_BOMBARD),
    SkillProfile("트리스켈리온의 폭포", "Triskelion Cascade", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("베리시움 현신", "Verisium Manifestations", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "verisium manifestation", SkillMotion.SUMMON),
    SkillProfile("전도성 방어막", "Voltaic Barrier", SkillElement.LIGHTNING, SkillForm.GROUND_RUNE, WeaponVisualType.NONE, null, SkillMotion.GROUND_RUNE),
    SkillProfile("수호결속 소환수", "Wardbound Minions", SkillElement.COLD, SkillForm.MINION, WeaponVisualType.STAFF, "wardbound caster", SkillMotion.SUMMON),
    SkillProfile("선대의 혼백", "Ancestral Spirits", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "ancestral spirit", SkillMotion.SUMMON),
    SkillProfile("종말", "Apocalypse", SkillElement.LIGHTNING, SkillForm.SKY_STRIKE, WeaponVisualType.STAFF, null, SkillMotion.SKY_BOMBARD),
    SkillProfile("아콘 오브 차율라", "Archon of Chayula", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("운명 정렬", "Align Fate", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("출혈의 혼합물", "Bleeding Concoction", SkillElement.PHYSICAL, SkillForm.GRENADE, WeaponVisualType.NONE, null, SkillMotion.GRENADE),
    SkillProfile("루잔의 덫", "Ruzhan's Trap", SkillElement.FIRE, SkillForm.COMMAND, WeaponVisualType.NONE, null, SkillMotion.COMMAND),
    SkillProfile("루잔의 광분", "Ruzhan's Fury", SkillElement.FIRE, SkillForm.COMMAND, WeaponVisualType.NONE, null, SkillMotion.COMMAND),
    SkillProfile("루잔의 선고", "Ruzhan's Reckoning", SkillElement.FIRE, SkillForm.COMMAND, WeaponVisualType.NONE, null, SkillMotion.COMMAND),
    SkillProfile("켈라리의 기만", "Kelari's Deception", SkillElement.PHYSICAL, SkillForm.SPIRIT_GUST, WeaponVisualType.NONE, null, SkillMotion.SPIRIT_GUST),
    SkillProfile("켈라리의 심판", "Kelari's Judgment", SkillElement.PHYSICAL, SkillForm.COMMAND, WeaponVisualType.NONE, null, SkillMotion.COMMAND),
    SkillProfile("나비라의 우물", "Navira's Well", SkillElement.PHYSICAL, SkillForm.COMMAND, WeaponVisualType.NONE, null, SkillMotion.COMMAND),
    SkillProfile("나비라의 파열", "Navira's Fracturing", SkillElement.COLD, SkillForm.COMMAND, WeaponVisualType.NONE, null, SkillMotion.COMMAND),
    SkillProfile("나비라의 오아시스", "Navira's Oasis", SkillElement.COLD, SkillForm.COMMAND, WeaponVisualType.NONE, null, SkillMotion.COMMAND),
    SkillProfile("켈라리의 악담", "Kelari's Malediction", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "carrion beetle", SkillMotion.SUMMON),
    SkillProfile("원소 표현", "Elemental Expression", SkillElement.FIRE, SkillForm.PROJECTILE, WeaponVisualType.STAFF, null, SkillMotion.FIREBALL),
    SkillProfile("원소 폭풍", "Elemental Storm", SkillElement.LIGHTNING, SkillForm.SKY_STRIKE, WeaponVisualType.STAFF, null, SkillMotion.SKY_BOMBARD),
    SkillProfile("비취에 갇힘", "Encase in Jade", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("폭발성 혼합물", "Explosive Concoction", SkillElement.FIRE, SkillForm.GRENADE, WeaponVisualType.NONE, null, SkillMotion.GRENADE),
    SkillProfile("전격의 혼합물", "Fulminating Concoction", SkillElement.LIGHTNING, SkillForm.GRENADE, WeaponVisualType.NONE, null, SkillMotion.GRENADE),
    SkillProfile("고결한 방어막", "Virtuous Barrier", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("명상", "Meditate", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("취약성의 순간", "Moment of Vulnerability", SkillElement.COLD, SkillForm.ELEMENT_NOVA, WeaponVisualType.STAFF, null, SkillMotion.ICE_NOVA),
    SkillProfile("산성 혼합물", "Acidic Concoction", SkillElement.PHYSICAL, SkillForm.GRENADE, WeaponVisualType.NONE, null, SkillMotion.GRENADE),
    SkillProfile("산산조각의 혼합물", "Shattering Concoction", SkillElement.COLD, SkillForm.GRENADE, WeaponVisualType.NONE, null, SkillMotion.FROST_BOMB),
    SkillProfile("불타는 검 루잔", "Ruzhan, the Blazing Sword", SkillElement.FIRE, SkillForm.MINION, WeaponVisualType.STAFF, "ruzhan", SkillMotion.SUMMON),
    SkillProfile("지옥불 사냥개 소환", "Summon Infernal Hound", SkillElement.FIRE, SkillForm.MINION, WeaponVisualType.STAFF, "infernal hound", SkillMotion.SUMMON),
    SkillProfile("더럽혀진 사막 켈라리", "Kelari, the Tainted Sands", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "kelari", SkillMotion.SUMMON),
    SkillProfile("최후의 신기루 나비라", "Navira, the Last Mirage", SkillElement.COLD, SkillForm.MINION, WeaponVisualType.STAFF, "navira", SkillMotion.SUMMON),
    SkillProfile("원소 쇄도", "Elemental Surge", SkillElement.COLD, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("족쇄 풀린 화신", "Unbound Avatar", SkillElement.FIRE, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("피 종기", "Blood Boil", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("명중 시 화염 주문", "Fire Spell on Hit", SkillElement.FIRE, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("악마 형상", "Demon Form", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("공허의 집중", "Hollow Focus", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("공허의 형상", "Hollow Form", SkillElement.PHYSICAL, SkillForm.WHIRL, WeaponVisualType.NONE, null, SkillMotion.CYCLONE),
    SkillProfile("공허의 공명", "Hollow Resonance", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("피할 수 없는 고뇌", "Inevitable Agony", SkillElement.PHYSICAL, SkillForm.CURSE, WeaponVisualType.STAFF, null, SkillMotion.CURSE),
    SkillProfile("균열 속으로", "Into the Breach", SkillElement.FIRE, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("무기 현현", "Manifest Weapon", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.SWORD, "manifest weapon", SkillMotion.SUMMON),
    SkillProfile("지정 사격", "Called Shots", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("신기루 명사수", "Mirage Deadeye", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.BOW, null, SkillMotion.SELF_BUFF),
    SkillProfile("원시 하사품", "Primal Bounty", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("여왕의 행진", "Queen's Procession", SkillElement.PHYSICAL, SkillForm.DASH, WeaponVisualType.NONE, null, SkillMotion.SHADOW_DASH),
    SkillProfile("의식 희생", "Ritual Sacrifice", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("마술의 수호", "Sorcery Ward", SkillElement.COLD, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("지원 사격", "Supporting Fire", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "artillery skeleton", SkillMotion.SUMMON),
    SkillProfile("무기 담금질", "Temper Weapon", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("시간의 균열", "Temporal Rift", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("시간 동결", "Time Freeze", SkillElement.COLD, SkillForm.ELEMENT_NOVA, WeaponVisualType.STAFF, null, SkillMotion.ICE_NOVA),
    SkillProfile("시간 단절", "Time Snap", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("혈기 쇄도", "Vivid Stampede", SkillElement.LIGHTNING, SkillForm.LEAP_SLAM, WeaponVisualType.MACE, null, SkillMotion.LEAP_SLAM),
    SkillProfile("공허 환상", "Void Illusion", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("야생 보호자", "Wild Protector", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "wild protector", SkillMotion.SUMMON),
    SkillProfile("연 끊기", "Untether", SkillElement.PHYSICAL, SkillForm.CURSE, WeaponVisualType.STAFF, null, SkillMotion.CURSE),
    SkillProfile("야생림의 선물", "Wildwood's Gifts", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("생명 잔류물", "Life Remnants", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("아즈메리 무리", "Azmerian Swarms", SkillElement.LIGHTNING, SkillForm.MINION, WeaponVisualType.STAFF, "azmerian swarms", SkillMotion.SUMMON),
    SkillProfile("아즈메리 늑대", "Azmerian Wolf", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "azmerian wolf", SkillMotion.SUMMON),
    SkillProfile("검은 화약 공세", "Black Powder Blitz", SkillElement.FIRE, SkillForm.AURA, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("천둥신의 진노", "Thundergod's Wrath", SkillElement.LIGHTNING, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("막기 시 시전", "Cast on Block", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("호신부 사용 시 시전", "Cast on Charm Use", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("혼돈의 쇄도", "Chaotic Surge", SkillElement.CHAOS, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("부패", "Decompose", SkillElement.CHAOS, SkillForm.POISON_CLOUD, WeaponVisualType.STAFF, null, SkillMotion.POISON_CLOUD),
    SkillProfile("치직대는 손바닥", "Crackling Palm", SkillElement.LIGHTNING, SkillForm.UNARMED, WeaponVisualType.NONE, null, SkillMotion.PUNCH),
    SkillProfile("진혼곡", "Requiem", SkillElement.COLD, SkillForm.CROSSBOW_VOLLEY, WeaponVisualType.CROSSBOW, null, SkillMotion.CROSSBOW_VOLLEY),
    SkillProfile("타쇄하는 공포", "Crushing Fear", SkillElement.PHYSICAL, SkillForm.DASH_STRIKE, WeaponVisualType.QUARTERSTAFF, null, SkillMotion.KILLING_PALM),
    SkillProfile("터지는 늪 두꺼비", "Bursting Fen Toad", SkillElement.CHAOS, SkillForm.MINION, WeaponVisualType.NONE, "witchtoad", SkillMotion.SUMMON),
    SkillProfile("미래-과거", "Future-Past", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("쌍둥이 쇄도", "Gemini Surge", SkillElement.FIRE, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("광기의 선구자", "Harbinger of Madness", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("하이에나 반려수", "Cackling Companions", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "cackling companions", SkillMotion.SUMMON),
    SkillProfile("얼음태풍", "Icestorm", SkillElement.COLD, SkillForm.SKY_STRIKE, WeaponVisualType.STAFF, null, SkillMotion.SKY_BOMBARD),
    SkillProfile("낙뢰", "Lightning Bolt", SkillElement.LIGHTNING, SkillForm.LIGHTNING_STRIKE, WeaponVisualType.STAFF, null, SkillMotion.LIGHTNING_STRIKE),
    SkillProfile("심야의 북극성", "Midnight Zenith", SkillElement.COLD, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("연무의 큰까마귀", "Mist Raven", SkillElement.CHAOS, SkillForm.MINION, WeaponVisualType.STAFF, "mist raven", SkillMotion.SUMMON),
    SkillProfile("용암 충격", "Molten Crash", SkillElement.FIRE, SkillForm.BEAR, WeaponVisualType.NONE, null, SkillMotion.BEAST_MAUL, BeastForm.BEAR),
    SkillProfile("녹아내린 소나기", "Molten Shower", SkillElement.FIRE, SkillForm.PROJECTILE, WeaponVisualType.NONE, null, SkillMotion.FIREBALL),
    SkillProfile("솟구치는 심야", "Soaring Midnight", SkillElement.COLD, SkillForm.SHIELD_THROW, WeaponVisualType.SHIELD, null, SkillMotion.SPEAR_THROW),
    SkillProfile("환영의 화살", "Phantasmal Arrow", SkillElement.FIRE, SkillForm.ARROW_RAIN, WeaponVisualType.BOW, null, SkillMotion.ARROW_RAIN),
    SkillProfile("힘의 정점", "Pinnacle of Power", SkillElement.FIRE, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("정의로운 강하", "Righteous Descent", SkillElement.PHYSICAL, SkillForm.LEAP_SLAM, WeaponVisualType.SPEAR, null, SkillMotion.LEAP_SLAM),
    SkillProfile("룬의 담금질", "Runic Tempering", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("핏빛 환락", "Sanguine Revelry", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("악의 파편", "Shattering Spite", SkillElement.PHYSICAL, SkillForm.ELEMENT_NOVA, WeaponVisualType.SPEAR, null, SkillMotion.ELEMENT_NOVA),
    SkillProfile("재생의 의례", "Rite of Restoration", SkillElement.PHYSICAL, SkillForm.GROUND_RUNE, WeaponVisualType.STAFF, null, SkillMotion.GROUND_RUNE),
    SkillProfile("혼백 그릇", "Spirit Vessel", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "spirit vessel", SkillMotion.SUMMON),
    SkillProfile("별붙이 맹공", "Starborn Onslaught", SkillElement.PHYSICAL, SkillForm.LEAP_SLAM, WeaponVisualType.MACE, null, SkillMotion.LEAP_SLAM),
    SkillProfile("별들의 응답", "The Stars Answer", SkillElement.PHYSICAL, SkillForm.ELEMENT_BURST, WeaponVisualType.WAND, null, SkillMotion.ELEMENT_BURST),
    SkillProfile("위풍당당한 여왕의 전령", "Herald of the Royal Queen", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("발라코의 책임", "Valako's Charge", SkillElement.LIGHTNING, SkillForm.ELEMENT_NOVA, WeaponVisualType.STAFF, null, SkillMotion.ELEMENT_NOVA),
    SkillProfile("위협", "Intimidate", SkillElement.PHYSICAL, SkillForm.CRY, WeaponVisualType.NONE, null, SkillMotion.WAR_CRY),
    SkillProfile("파편 덫", "Shrapnel Trap", SkillElement.PHYSICAL, SkillForm.TRAP, WeaponVisualType.NONE, null, SkillMotion.TRAP),
    SkillProfile("화염술의 맹약", "Pyromantic Pact", SkillElement.FIRE, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("악마 신관", "Demon Magus", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "demon magus", SkillMotion.SUMMON),
    SkillProfile("연막", "Shroud", SkillElement.PHYSICAL, SkillForm.DASH, WeaponVisualType.DAGGER, null, SkillMotion.SHADOW_DASH),
    SkillProfile("고르의 계약", "Covenant of Ghorr", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "carrion flies", SkillMotion.SUMMON),
    SkillProfile("베이다트의 계약", "Covenant of Beidat", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("크타쉬의 성약", "Covenant of K'Tash", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("비전 흘려보내기", "Arcane Parry", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("어둠의 망토", "Cloak of Darkness", SkillElement.PHYSICAL, SkillForm.DARKNESS, WeaponVisualType.NONE, null, SkillMotion.DARKNESS),
    SkillProfile("희생양", "Scapegoat", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("화살침 덫", "Dart Traps", SkillElement.CHAOS, SkillForm.TRAP, WeaponVisualType.NONE, null, SkillMotion.TRAP),
    SkillProfile("고철 수집가", "Scrap Collector", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("단두대", "Guillotine", SkillElement.PHYSICAL, SkillForm.SLAM, WeaponVisualType.MACE, null, SkillMotion.SLAM),
    SkillProfile("강철 비", "Rain of Steel", SkillElement.PHYSICAL, SkillForm.ARROW_RAIN, WeaponVisualType.SWORD, null, SkillMotion.ARROW_RAIN),
    SkillProfile("명예결속 칼날", "Honourbound Blade", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("해방자의 전차", "Liberator's Chariot", SkillElement.PHYSICAL, SkillForm.WHIRL, WeaponVisualType.NONE, null, SkillMotion.CYCLONE),
    SkillProfile("종자 소환", "Summon Squire", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "squire", SkillMotion.SUMMON),
    SkillProfile("카루이 전기", "Karui Standard", SkillElement.PHYSICAL, SkillForm.BANNER, WeaponVisualType.NONE, null, SkillMotion.BANNER),
    SkillProfile("바알 전기", "Vaal Standard", SkillElement.PHYSICAL, SkillForm.BANNER, WeaponVisualType.NONE, null, SkillMotion.BANNER),
    SkillProfile("마라케스 전기", "Maraketh Standard", SkillElement.PHYSICAL, SkillForm.BANNER, WeaponVisualType.NONE, null, SkillMotion.BANNER),
    SkillProfile("에조미어 전기", "Ezomyte Standard", SkillElement.PHYSICAL, SkillForm.BANNER, WeaponVisualType.NONE, null, SkillMotion.BANNER),
    SkillProfile("어둠에 휩싸기", "Engulf in Darkness", SkillElement.PHYSICAL, SkillForm.CURSE, WeaponVisualType.NONE, null, SkillMotion.CURSE),
    SkillProfile("비상 대책", "Contingency Plan", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.DAGGER, null, SkillMotion.SELF_BUFF),
    SkillProfile("피의 격노", "Blood Rage", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("녹아내린 용광로", "Molten Forge", SkillElement.FIRE, SkillForm.SKY_STRIKE, WeaponVisualType.MACE, null, SkillMotion.SKY_BOMBARD),
    SkillProfile("영혼 추출", "Soul Extraction", SkillElement.CHAOS, SkillForm.BEAM, WeaponVisualType.NONE, null, SkillMotion.CHANNEL_BEAM),
    SkillProfile("이중성", "Duplicity", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.DAGGER, null, SkillMotion.SELF_BUFF),
    SkillProfile("칼날 소용돌이", "Blade Vortex", SkillElement.PHYSICAL, SkillForm.BLADE_VORTEX, WeaponVisualType.DAGGER, null, SkillMotion.BLADE_VORTEX),
    SkillProfile("밤의 칼날", "Blade of Night", SkillElement.PHYSICAL, SkillForm.DASH_STRIKE, WeaponVisualType.DAGGER, null, SkillMotion.KILLING_PALM),
    SkillProfile("천상의 단도", "Ethereal Knives", SkillElement.CHAOS, SkillForm.KNIVES, WeaponVisualType.DAGGER, null, SkillMotion.ETHEREAL_KNIVES),
    SkillProfile("그림자 공격", "Shadow Assault", SkillElement.PHYSICAL, SkillForm.MULTI_STRIKE, WeaponVisualType.DAGGER, null, SkillMotion.STAB),
    SkillProfile("기폭", "Detonate", SkillElement.PHYSICAL, SkillForm.TRAP, WeaponVisualType.NONE, null, SkillMotion.TRAP),
    SkillProfile("집속 덫", "Cluster Trap", SkillElement.PHYSICAL, SkillForm.TRAP, WeaponVisualType.NONE, null, SkillMotion.TRAP),
    SkillProfile("전기 처형 덫", "Electrocution Trap", SkillElement.LIGHTNING, SkillForm.TRAP, WeaponVisualType.NONE, null, SkillMotion.TRAP),
    SkillProfile("동결의 덫", "Freezing Trap", SkillElement.COLD, SkillForm.TRAP, WeaponVisualType.NONE, null, SkillMotion.TRAP),
    SkillProfile("뇌진탕 덫", "Concussive Trap", SkillElement.PHYSICAL, SkillForm.TRAP, WeaponVisualType.NONE, null, SkillMotion.TRAP),
    SkillProfile("무의 덫", "Null Trap", SkillElement.CHAOS, SkillForm.TRAP, WeaponVisualType.NONE, null, SkillMotion.TRAP),
    SkillProfile("전염성 사격 공세", "Pestilent Volley", SkillElement.CHAOS, SkillForm.KNIVES, WeaponVisualType.DAGGER, null, SkillMotion.ETHEREAL_KNIVES),
    SkillProfile("화염 덫", "Fire Trap", SkillElement.FIRE, SkillForm.TRAP, WeaponVisualType.NONE, null, SkillMotion.TRAP),
    SkillProfile("독 덫", "Poison Trap", SkillElement.CHAOS, SkillForm.TRAP, WeaponVisualType.NONE, null, SkillMotion.TRAP),
    SkillProfile("그림자 추출", "Shadow Extraction", SkillElement.PHYSICAL, SkillForm.MULTI_STRIKE, WeaponVisualType.DAGGER, null, SkillMotion.STAB),
    SkillProfile("일식", "Eclipse", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("음울한 협상", "Grim Bargain", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("피 묻은 칼날", "Bloodied Blade", SkillElement.PHYSICAL, SkillForm.MULTI_STRIKE, WeaponVisualType.SWORD, null, SkillMotion.STAB),
    SkillProfile("모래 휩쓸기", "Sand Scour", SkillElement.PHYSICAL, SkillForm.WIND, WeaponVisualType.SWORD, null, SkillMotion.WIND_BLADE),
    SkillProfile("교전", "Engage", SkillElement.PHYSICAL, SkillForm.SHIELD, WeaponVisualType.SWORD, null, SkillMotion.SHIELD_CHARGE),
    SkillProfile("충전 베기", "Charged Slash", SkillElement.LIGHTNING, SkillForm.WIND, WeaponVisualType.SWORD, null, SkillMotion.WIND_BLADE),
    SkillProfile("대지 분리", "Earthrend", SkillElement.PHYSICAL, SkillForm.FISSURE, WeaponVisualType.SWORD, null, SkillMotion.FISSURE),
    SkillProfile("실혈", "Haemorrhage", SkillElement.PHYSICAL, SkillForm.MULTI_STRIKE, WeaponVisualType.SWORD, null, SkillMotion.STAB),
    SkillProfile("칼날 내리꽂기", "Blade Plunge", SkillElement.PHYSICAL, SkillForm.GROUND_DOT, WeaponVisualType.SWORD, null, SkillMotion.GROUND_ZONE),
    SkillProfile("찢는 질주", "Rending Dash", SkillElement.PHYSICAL, SkillForm.DASH_STRIKE, WeaponVisualType.SWORD, null, SkillMotion.KILLING_PALM),
    SkillProfile("천공", "Perforate", SkillElement.PHYSICAL, SkillForm.MULTI_STRIKE, WeaponVisualType.SWORD, null, SkillMotion.SPEAR_THRUST),
    SkillProfile("회오리바람", "Cyclone", SkillElement.PHYSICAL, SkillForm.WHIRL, WeaponVisualType.SWORD, null, SkillMotion.CYCLONE),
    SkillProfile("저미는 바람", "Slicing Winds", SkillElement.PHYSICAL, SkillForm.WIND, WeaponVisualType.SWORD, null, SkillMotion.WIND_BLADE),
    SkillProfile("메아리치는 타격", "Echoing Strikes", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.SWORD, null, SkillMotion.SELF_BUFF),
    SkillProfile("칼날 도관", "Blade Conduit", SkillElement.LIGHTNING, SkillForm.ELEMENT_BURST, WeaponVisualType.SWORD, null, SkillMotion.ELEMENT_BURST),
    SkillProfile("세계절단자", "Worldcutter", SkillElement.PHYSICAL, SkillForm.MULTI_STRIKE, WeaponVisualType.SWORD, null, SkillMotion.STAB),
    SkillProfile("맹독 타격", "Viper Strike", SkillElement.CHAOS, SkillForm.STAB, WeaponVisualType.DAGGER, null, SkillMotion.STAB),
    SkillProfile("칼날 선회", "Whirling Blades", SkillElement.PHYSICAL, SkillForm.KNIVES, WeaponVisualType.DAGGER, null, SkillMotion.ETHEREAL_KNIVES),
    SkillProfile("저주받은 자의 속삭임", "Whispers of the Damned", SkillElement.CHAOS, SkillForm.CURSE, WeaponVisualType.DAGGER, null, SkillMotion.CURSE),
    SkillProfile("악몽", "Nightmare", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.DAGGER, null, SkillMotion.SELF_BUFF),
    SkillProfile("투사된 신기루", "Projected Mirage", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.STAFF, null, SkillMotion.SELF_BUFF),
    SkillProfile("끓어오르는 금속", "Seething Metal", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.SWORD, null, SkillMotion.SELF_BUFF),
    SkillProfile("꿰기", "Skewer", SkillElement.PHYSICAL, SkillForm.STAB, WeaponVisualType.SWORD, null, SkillMotion.STAB),
    SkillProfile("검투사의 기량", "Gladiator's Prowess", SkillElement.PHYSICAL, SkillForm.WHIRL, WeaponVisualType.SWORD, null, SkillMotion.WHIRLING_ASSAULT),
    SkillProfile("내장 적출", "Eviscerate", SkillElement.PHYSICAL, SkillForm.STRIKE, WeaponVisualType.SWORD, null, SkillMotion.FLICKER),
    SkillProfile("모래돌풍", "Sandblast", SkillElement.PHYSICAL, SkillForm.WIND, WeaponVisualType.SWORD, null, SkillMotion.WIND_BLADE),
    SkillProfile("충격과 경외", "Shock and Awe", SkillElement.LIGHTNING, SkillForm.SELF_BUFF, WeaponVisualType.SWORD, null, SkillMotion.SELF_BUFF),
    SkillProfile("삐죽삐죽한 칼날", "Jagged Edge", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("코브라 채찍", "Cobra Lash", SkillElement.CHAOS, SkillForm.CHAIN, WeaponVisualType.DAGGER, null, SkillMotion.CHAIN_BOLT),
    SkillProfile("독사의 이빨", "Viper's Bite", SkillElement.CHAOS, SkillForm.STAB, WeaponVisualType.DAGGER, null, SkillMotion.STAB),
    SkillProfile("엮는 자의 덫", "Weaver's Trap", SkillElement.PHYSICAL, SkillForm.TRAP, WeaponVisualType.NONE, null, SkillMotion.TRAP),
    SkillProfile("솔레라이의 혼백", "Spirits of Solerai", SkillElement.FIRE, SkillForm.AURA, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("충격 탄환", "Galvanic Rounds", SkillElement.LIGHTNING, SkillForm.CROSSBOW_VOLLEY, WeaponVisualType.CROSSBOW, null, SkillMotion.CROSSBOW_VOLLEY),
    SkillProfile("감전 파열 파편", "Shockburst Shards", SkillElement.LIGHTNING, SkillForm.CROSSBOW_VOLLEY, WeaponVisualType.CROSSBOW, null, SkillMotion.CROSSBOW_VOLLEY),
    SkillProfile("타쇄하는 대지", "Crushing Earth", SkillElement.PHYSICAL, SkillForm.PROJECTILE, WeaponVisualType.STAFF, null, SkillMotion.PHYSICAL_BOLT),
    SkillProfile("불타는 인형", "Burning Effigy", SkillElement.FIRE, SkillForm.TOTEM, WeaponVisualType.STAFF, null, SkillMotion.TOTEM),
    SkillProfile("말리가로의 추출", "Maligaros Extraction", SkillElement.PHYSICAL, SkillForm.PROJECTILE, WeaponVisualType.DAGGER, null, SkillMotion.PHYSICAL_BOLT),
    SkillProfile("독소 방출", "Release Toxins", SkillElement.CHAOS, SkillForm.ELEMENT_BURST, WeaponVisualType.NONE, null, SkillMotion.ELEMENT_BURST),
    SkillProfile("겨울의 조각", "Shard of Winter", SkillElement.COLD, SkillForm.PROJECTILE, WeaponVisualType.STAFF, null, SkillMotion.FROST_BOLT),
    SkillProfile("덧없음", "Transience", SkillElement.PHYSICAL, SkillForm.AURA, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("도관", "Conduit", SkillElement.LIGHTNING, SkillForm.CHAIN, WeaponVisualType.SWORD, null, SkillMotion.LIGHTNING_BOLT),
    SkillProfile("피추적자", "Bloodstalker", SkillElement.PHYSICAL, SkillForm.DASH, WeaponVisualType.DAGGER, null, SkillMotion.SHADOW_DASH),
    SkillProfile("루잔의 책략", "Ruzhan's Gambit", SkillElement.FIRE, SkillForm.COMMAND, WeaponVisualType.SWORD, null, SkillMotion.COMMAND),
    SkillProfile("암살자의 징표", "Assassin's Mark", SkillElement.PHYSICAL, SkillForm.MARK, WeaponVisualType.NONE, null, SkillMotion.MARK),
    SkillProfile("불길의 수호자", "Keeper of the Flame", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.QUARTERSTAFF, "keeper of the flame", SkillMotion.SUMMON),
    SkillProfile("몽상가의 길", "Dreamer's Path", SkillElement.CHAOS, SkillForm.DASH, WeaponVisualType.NONE, null, SkillMotion.SHADOW_DASH),
    SkillProfile("지배", "Dominate", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.STAFF, "dominated monster", SkillMotion.SUMMON),
    SkillProfile("차율라의 전령", "Herald of Chayula", SkillElement.CHAOS, SkillForm.AURA, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("그림자 속으로", "Into The Shadows", SkillElement.PHYSICAL, SkillForm.DARKNESS, WeaponVisualType.NONE, null, SkillMotion.DARKNESS),
    SkillProfile("피 저장고", "Blood Reservoir", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("가속된 성장", "Accelerated Growth", SkillElement.PHYSICAL, SkillForm.ELEMENT_BURST, WeaponVisualType.NONE, null, SkillMotion.ELEMENT_BURST),
    SkillProfile("뼈 파편", "Bone Shrapnel", SkillElement.PHYSICAL, SkillForm.ELEMENT_BURST, WeaponVisualType.NONE, null, SkillMotion.ELEMENT_BURST),
    SkillProfile("분화구", "Crater", SkillElement.FIRE, SkillForm.FISSURE, WeaponVisualType.MACE, null, SkillMotion.FISSURE),
    SkillProfile("원소 방출", "Elemental Discharge", SkillElement.FIRE, SkillForm.ELEMENT_BURST, WeaponVisualType.NONE, null, SkillMotion.ELEMENT_BURST),
    SkillProfile("모래 점멸", "Sand Blink", SkillElement.PHYSICAL, SkillForm.DASH, WeaponVisualType.NONE, null, SkillMotion.SHADOW_DASH),
    SkillProfile("크타쉬의 계약", "Covenant of KTash", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    // 1.0.0b~1.0.1에 추가된 부여·전직·고유 스킬
    SkillProfile("닻 낙하", "Anchor Drop", SkillElement.PHYSICAL, SkillForm.SLAM, WeaponVisualType.MACE, null, SkillMotion.SLAM),
    SkillProfile("한기의 회오리바람", "Arctic Cyclone", SkillElement.COLD, SkillForm.WHIRL, WeaponVisualType.SWORD, null, SkillMotion.CYCLONE),
    SkillProfile("한기의 무덤", "Arctic Tomb", SkillElement.COLD, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("빛의 보루", "Bastion of Light", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("박쥐날개 안개", "Batwing Brume", SkillElement.PHYSICAL, SkillForm.CLEAVE, WeaponVisualType.DAGGER, null, SkillMotion.CLEAVE),
    SkillProfile("딱정벌레 무리", "Beetle Swarm", SkillElement.PHYSICAL, SkillForm.COMMAND, WeaponVisualType.NONE, null, SkillMotion.COMMAND),
    SkillProfile("맹렬한 섬광", "Blazing Glare", SkillElement.FIRE, SkillForm.ELEMENT_BURST, WeaponVisualType.NONE, null, SkillMotion.ELEMENT_BURST),
    SkillProfile("맹렬한 소용돌이", "Blazing Vortex", SkillElement.PHYSICAL, SkillForm.PROJECTILE, WeaponVisualType.BOW, null, SkillMotion.PHYSICAL_BOLT),
    SkillProfile("루나리스의 축복", "Blessing of Lunaris", SkillElement.COLD, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("연회의 칼날", "Feasting Blade", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("피의 희생", "Blood Sacrifice", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("서리불꽃", "Frostflame", SkillElement.COLD, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("뼈창의 장", "Bonespear Field", SkillElement.PHYSICAL, SkillForm.CLEAVE, WeaponVisualType.SPEAR, null, SkillMotion.CLEAVE),
    SkillProfile("벙커 파괴자", "Bunkerbuster", SkillElement.FIRE, SkillForm.ELEMENT_NOVA, WeaponVisualType.NONE, null, SkillMotion.ELEMENT_NOVA),
    SkillProfile("폭풍 시전자", "Storm Caster", SkillElement.LIGHTNING, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("양초 제작자의 소각", "Candlemaker's Incinerate", SkillElement.FIRE, SkillForm.BEAM, WeaponVisualType.NONE, null, SkillMotion.CHANNEL_BEAM),
    SkillProfile("차율라의 손아귀", "Chayula's Grasp", SkillElement.CHAOS, SkillForm.GROUND_RUNE, WeaponVisualType.NONE, null, SkillMotion.GROUND_RUNE),
    SkillProfile("커튼콜", "Curtain Call", SkillElement.PHYSICAL, SkillForm.ELEMENT_BURST, WeaponVisualType.NONE, null, SkillMotion.ELEMENT_BURST),
    SkillProfile("춤추는 신기루", "Dancing Mirages", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("메달리온 강화", "Empower Medallion", SkillElement.PHYSICAL, SkillForm.BEAM, WeaponVisualType.NONE, null, SkillMotion.CHANNEL_BEAM),
    SkillProfile("오래 남는 유산", "Enduring Legacy", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("영원한 비명", "Eternal Screams", SkillElement.PHYSICAL, SkillForm.ELEMENT_BURST, WeaponVisualType.NONE, null, SkillMotion.ELEMENT_BURST),
    SkillProfile("아그나의 송곳니", "Fangs of Agnar", SkillElement.COLD, SkillForm.SLAM, WeaponVisualType.SWORD, null, SkillMotion.SLAM),
    SkillProfile("불길보행자", "Flamewalker", SkillElement.FIRE, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("곰팡이 지형", "Fungal Terrain", SkillElement.PHYSICAL, SkillForm.GROUND_RUNE, WeaponVisualType.NONE, null, SkillMotion.GROUND_RUNE),
    SkillProfile("간헐천", "Geyser", SkillElement.COLD, SkillForm.ELEMENT_NOVA, WeaponVisualType.NONE, null, SkillMotion.ELEMENT_NOVA),
    SkillProfile("신성 화염의 연결", "Holyflame Link", SkillElement.FIRE, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("게으른 손", "Idle Hands", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("지옥불 걸음", "Infernal Step", SkillElement.FIRE, SkillForm.DASH_STRIKE, WeaponVisualType.SWORD, null, SkillMotion.KILLING_PALM),
    SkillProfile("역학 과부하", "Kinetic Overload", SkillElement.PHYSICAL, SkillForm.SHIELD, WeaponVisualType.CROSSBOW, null, SkillMotion.SHIELD_CHARGE),
    SkillProfile("무광의 추적자", "Lightless Stalker", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.NONE, null, SkillMotion.SUMMON),
    SkillProfile("자기 희생", "Self Sacrifice", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("산의 흔적", "Mountain's Wake", SkillElement.PHYSICAL, SkillForm.SLAM, WeaponVisualType.MACE, null, SkillMotion.SLAM),
    SkillProfile("참나무맹세 불길", "Oaksworn Flame", SkillElement.FIRE, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("완벽한 뽑기", "Perfect Draw", SkillElement.CHAOS, SkillForm.DASH_STRIKE, WeaponVisualType.SWORD, null, SkillMotion.KILLING_PALM),
    SkillProfile("완벽한 돌풍", "Perfect Squall", SkillElement.PHYSICAL, SkillForm.PROJECTILE, WeaponVisualType.BOW, null, SkillMotion.PHYSICAL_BOLT),
    SkillProfile("권능의 지맥", "Power Leylines", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("광휘", "Radiance", SkillElement.FIRE, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("허스크 소환", "Raise Husk", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.NONE, null, SkillMotion.SUMMON),
    SkillProfile("투영", "Reflection", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.SWORD, null, SkillMotion.SELF_BUFF),
    SkillProfile("독사 운반자", "Serpent Bearer", SkillElement.CHAOS, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("그림자 환상", "Shadow Illusion", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("그림자걸음", "Shadowstep", SkillElement.PHYSICAL, SkillForm.DASH, WeaponVisualType.NONE, null, SkillMotion.SHADOW_DASH),
    SkillProfile("모래의 공성전", "Siege of Sands", SkillElement.PHYSICAL, SkillForm.BEAM, WeaponVisualType.SWORD, null, SkillMotion.CHANNEL_BEAM),
    SkillProfile("사이렌의 비늘", "Siren's Scales", SkillElement.COLD, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("돌의 수호", "Stone Ward", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.SELF_BUFF),
    SkillProfile("폭풍사냥", "Stormhunt", SkillElement.LIGHTNING, SkillForm.WOLF, WeaponVisualType.NONE, null, SkillMotion.BEAST_MAUL),
    SkillProfile("나마후의 혼백", "Spirit of Ngamahu", SkillElement.FIRE, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("시간 속 정지", "Suspend in Time", SkillElement.PHYSICAL, SkillForm.SELF_BUFF, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("타살리오의 돌진", "Tasalio's Charge", SkillElement.COLD, SkillForm.SPEAR_THRUST, WeaponVisualType.SPEAR, null, SkillMotion.SPEAR_THRUST),
    SkillProfile("현실 찢기", "Tear Through Reality", SkillElement.FIRE, SkillForm.DASH_STRIKE, WeaponVisualType.SWORD, null, SkillMotion.KILLING_PALM),
    SkillProfile("천둥 같은 충격", "Thunderous Impact", SkillElement.LIGHTNING, SkillForm.SLAM, WeaponVisualType.MACE, null, SkillMotion.SLAM),
    SkillProfile("혈월 수정", "Bloodmoon Crystals", SkillElement.PHYSICAL, SkillForm.PROJECTILE, WeaponVisualType.NONE, null, SkillMotion.PHYSICAL_BOLT),
    SkillProfile("온기", "Warmth", SkillElement.FIRE, SkillForm.AURA, WeaponVisualType.NONE, null, SkillMotion.AURA_PULSE),
    SkillProfile("늑대인간 무리", "Werewolf Pack", SkillElement.PHYSICAL, SkillForm.MINION, WeaponVisualType.NONE, null, SkillMotion.SUMMON),
    // END GEMS
    )


    private val ENGLISH: Map<String, SkillProfile> = buildMap {
        for (profile in GEMS) {
            if (profile.en.isNotBlank()) {
                put(normalize(profile.en), profile)
                put(profile.en.lowercase().trim(), profile)
            }
        }
    }

    private val KOREAN: Map<String, SkillProfile> = buildMap {
        for (profile in GEMS) if (profile.ko.isNotBlank()) put(normalize(profile.ko), profile)
    }

    /** 이름 비교용 — 공백·어퍼스트로피·하이픈을 없앤다 */
    fun normalize(text: String): String =
        text.lowercase().replace("'", "").replace("’", "").replace("-", " ").replace(Regex("\\s+"), " ").trim()

    /** 카탈로그 항목 하나의 동작 */
    fun of(item: CatalogItem): SkillProfile =
        ofNames(item.nameEn, item.name, item.tags, item.summary)

    /**
     * 이름·태그·설명으로 동작을 고른다.
     * 카탈로그 표에 있으면 그대로 쓰고, 새 스킬만 규칙으로 고른다.
     */
    fun ofNames(
        nameEn: String,
        nameKo: String = "",
        tags: List<String> = emptyList(),
        summary: String = "",
    ): SkillProfile {
        tableLookup(nameEn, nameKo)?.let { return it }
        val element = elementOf(tags, summary, nameEn, nameKo)
        val form = formOf(tags, summary, nameEn, nameKo)
        val weapon = weaponOf(form, element, tags, summary, nameEn, nameKo)
        return SkillProfile(nameKo, nameEn, element, form, weapon, minionKeyOf(nameEn, nameKo, tags))
    }

    /** 표에서 이름으로 찾는다 (영문·한글) */
    fun tableLookup(nameEn: String, nameKo: String = ""): SkillProfile? {
        // 어느 자리에 어떤 언어가 들어와도 찾는다 (PoB는 영문, 카탈로그는 한글 이름을 준다).
        if (nameEn.isNotBlank()) {
            ENGLISH[normalize(nameEn)]?.let { return it }
            ENGLISH[nameEn.lowercase().trim()]?.let { return it }
            KOREAN[normalize(nameEn)]?.let { return it }
        }
        if (nameKo.isNotBlank()) {
            KOREAN[normalize(nameKo)]?.let { return it }
            ENGLISH[normalize(nameKo)]?.let { return it }
        }
        return null
    }

    /** 이 이름이 카탈로그 표에 있는지 (검증·리포트용) */
    fun isTableKnown(nameEn: String, nameKo: String = ""): Boolean = tableLookup(nameEn, nameKo) != null

    // ---------------------------------------------------------------- 규칙

    private fun has(text: String, vararg keys: String) = keys.any { text.contains(it) }

    /** 태그에 적힌 속성 — 여러 개면 이름·설명이 먼저 말한 쪽 */
    private fun elementOf(tags: List<String>, summary: String, nameEn: String, nameKo: String): SkillElement {
        val present = tags.mapNotNull { tag ->
            when (tag) {
                "물리" -> SkillElement.PHYSICAL
                "화염" -> SkillElement.FIRE
                "냉기" -> SkillElement.COLD
                "번개" -> SkillElement.LIGHTNING
                "카오스" -> SkillElement.CHAOS
                else -> null
            }
        }.distinct()
        val nonPhys = present.filter { it != SkillElement.PHYSICAL }
        if (nonPhys.size > 1) {
            val text = (nameKo + " " + nameEn + " " + summary).lowercase()
            val byName = when {
                has(text, "화염", "불", "fire") && SkillElement.FIRE in nonPhys -> SkillElement.FIRE
                has(text, "냉기", "얼음", "cold", "frost", "ice") && SkillElement.COLD in nonPhys -> SkillElement.COLD
                has(text, "번개", "전기", "lightning", "volt") && SkillElement.LIGHTNING in nonPhys -> SkillElement.LIGHTNING
                else -> null
            }
            return byName ?: nonPhys.first()
        }
        if (nonPhys.size == 1) return nonPhys.first()
        if (present.isNotEmpty()) return SkillElement.PHYSICAL
        val text = summary.lowercase()
        return when {
            has(text, "카오스", "중독", "독성", "부패") -> SkillElement.CHAOS
            has(text, "화염", "점화", "불타", "용암", "마그마") -> SkillElement.FIRE
            has(text, "냉기", "동결", "얼음", "서리") -> SkillElement.COLD
            has(text, "번개", "감전", "벼락") -> SkillElement.LIGHTNING
            else -> SkillElement.PHYSICAL
        }
    }

    private fun formOf(tags: List<String>, summary: String, nameEn: String, nameKo: String): SkillForm {
        val t = tags.toSet()
        val text = (nameKo + " " + nameEn + " " + summary).lowercase()
        fun has2(vararg keys: String) = keys.any { text.contains(it) }
        return when {
            "소환수" in t || "반려수" in t -> when {
                "명령" in t -> SkillForm.COMMAND
                has2("공물", "offering", "으스스한 연회", "grim feast", "희생", "sacrifice") -> SkillForm.SELF_BUFF
                else -> SkillForm.MINION
            }
            "명령" in t -> SkillForm.COMMAND
            "징표" in t -> SkillForm.MARK
            "저주" in t || summary.contains("저주를 걸") -> SkillForm.CURSE
            "덫" in t -> SkillForm.TRAP
            "토템" in t -> SkillForm.TOTEM
            "함성" in t && "형태 변환" !in t -> SkillForm.CRY
            "깃발" in t -> SkillForm.BANNER
            "형태 변환" in t -> when {
                "곰" in t -> SkillForm.BEAR
                "늑대인간" in t -> SkillForm.WOLF
                "와이번" in t -> if (has2("기름")) SkillForm.OIL else SkillForm.WYVERN
                else -> SkillForm.SELF_BUFF
            }
            "근접" in t -> when {
                "강타" in t -> if (has2("도약", "leap")) SkillForm.LEAP_SLAM else SkillForm.SLAM
                has2("창") -> SkillForm.SPEAR_THRUST
                has2("육척봉") -> SkillForm.STAFF_SPIN
                has2("방패") -> SkillForm.SHIELD
                has2("도리깨") -> SkillForm.FLAIL
                has2("주먹", "비무장") -> SkillForm.UNARMED
                has2("도끼", "검", "단검", "클로") -> SkillForm.STRIKE
                "투사체" in t -> SkillForm.SPEAR_THROW
                else -> SkillForm.STRIKE
            }
            "탄약" in t -> if ("유탄" in t) SkillForm.GRENADE else SkillForm.CROSSBOW_VOLLEY
            "유탄" in t -> SkillForm.GRENADE
            "투사체" in t -> when {
                "공격" in t && has2("화살", "활") -> SkillForm.BOW
                "주문" in t -> SkillForm.PROJECTILE
                else -> SkillForm.PROJECTILE
            }
            "집중 유지" in t -> SkillForm.BEAM
            "폭발" in t -> SkillForm.ELEMENT_BURST
            "주문" in t && "효과 범위" in t -> SkillForm.ELEMENT_NOVA
            "오라" in t -> SkillForm.AURA
            "버프" in t || "유지형" in t || "발동" in t || "메타" in t || "기원" in t -> SkillForm.SELF_BUFF
            "이동 전용" in t -> SkillForm.DASH
            "공격" in t -> SkillForm.STRIKE
            else -> SkillForm.SELF_BUFF
        }
    }

    private fun weaponOf(
        form: SkillForm,
        element: SkillElement,
        tags: List<String>,
        summary: String,
        nameEn: String,
        nameKo: String,
    ): WeaponVisualType = when (form) {
        SkillForm.BOW, SkillForm.VOLLEY, SkillForm.ARROW_RAIN, SkillForm.LIGHTNING_ARROW,
        SkillForm.ICE_SHOT, SkillForm.TORNADO_SHOT, SkillForm.POISON_CLOUD, SkillForm.CROSSBOW,
        SkillForm.CROSSBOW_VOLLEY, SkillForm.GRENADE -> if ("탄약" in tags || has(nameEn + summary, "유탄", "grenade")) {
            WeaponVisualType.CROSSBOW
        } else {
            WeaponVisualType.BOW
        }
        SkillForm.SPEAR_THRUST, SkillForm.SPEAR_THROW, SkillForm.SHIELD_THROW -> WeaponVisualType.SPEAR
        SkillForm.STAFF_SPIN, SkillForm.WHIRL -> WeaponVisualType.QUARTERSTAFF
        SkillForm.SHIELD -> WeaponVisualType.SHIELD
        SkillForm.FLAIL -> WeaponVisualType.FLAIL
        SkillForm.UNARMED, SkillForm.CURSE, SkillForm.MARK, SkillForm.AURA, SkillForm.CRY,
        SkillForm.BANNER, SkillForm.TRAP, SkillForm.TOTEM, SkillForm.SELF_BUFF, SkillForm.GROUND_RUNE,
        SkillForm.BEAR, SkillForm.WOLF, SkillForm.WYVERN, SkillForm.OIL, SkillForm.SPARK,
        SkillForm.FROST_BOMB, SkillForm.OIL_GRENADE, SkillForm.BEAST_HOWL, SkillForm.DARKNESS, SkillForm.SPIRIT_GUST -> WeaponVisualType.NONE
        SkillForm.SLAM, SkillForm.LEAP_SLAM, SkillForm.FISSURE -> WeaponVisualType.MACE
        SkillForm.STRIKE, SkillForm.MULTI_STRIKE, SkillForm.STAB, SkillForm.CLEAVE, SkillForm.WHIRLING_ASSAULT,
        SkillForm.WHIRL_SLASH, SkillForm.BELL, SkillForm.DASH_STRIKE, SkillForm.FLICKER, SkillForm.DASH,
        SkillForm.WIND, SkillForm.KNIVES, SkillForm.BLADE_VORTEX -> WeaponVisualType.SWORD
        else -> if (element == SkillElement.PHYSICAL) WeaponVisualType.STAFF else WeaponVisualType.STAFF
    }

    private fun minionKeyOf(nameEn: String, nameKo: String, tags: List<String>): String? =
        if ("소환수" in tags || "반려수" in tags) Minions.typeOf(nameEn.ifBlank { nameKo })?.key else null

    /**
     * 표에 있는 스킬 전부 — 검증 리포트와 테스트가 쓴다.
     * (카탈로그 461개를 그대로 옮긴 표)
     */
    val ALL: List<SkillProfile> get() = GEMS

}
